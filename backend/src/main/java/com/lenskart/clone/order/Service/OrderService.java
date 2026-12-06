package com.lenskart.clone.order.Service;

import com.lenskart.clone.cart.Service.CartService;
import com.lenskart.clone.cart.dto.CartItemDto;
import com.lenskart.clone.cart.dto.CartResponse;
import com.lenskart.clone.cart.entity.Cart;
import com.lenskart.clone.cart.repository.CartRepository;
import com.lenskart.clone.catalog.repository.ProductVariantRepository;
import com.lenskart.clone.order.dto.OrderPageResponse;
import com.lenskart.clone.order.dto.OrderResponse;
import com.lenskart.clone.order.dto.PlaceOrderRequest;
import com.lenskart.clone.order.entity.Order;
import com.lenskart.clone.order.entity.OrderItem;
import com.lenskart.clone.order.entity.Payment;
import com.lenskart.clone.order.repository.OrderItemRepository;
import com.lenskart.clone.order.repository.OrderRepository;
import com.lenskart.clone.order.repository.PaymentRepository;
import com.lenskart.clone.user.config.ApiException;
import com.lenskart.clone.user.entity.Address;
import com.lenskart.clone.user.entity.User;
import com.lenskart.clone.user.repository.AddressRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.RoundingMode;
import java.util.*;

@Service
public class OrderService {

    private static final Set<String> ALLOWED_METHODS = Set.of("COD", "FAKE_PREPAID");

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final ProductVariantRepository variantRepository;
    private final CartService cartService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            PaymentRepository paymentRepository,
            AddressRepository addressRepository,
            CartRepository cartRepository,
            ProductVariantRepository variantRepository,
            CartService cartService
    ) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.addressRepository = addressRepository;
        this.cartRepository = cartRepository;
        this.variantRepository = variantRepository;
        this.cartService = cartService;
    }

    @Transactional
    public OrderResponse placeOrder(User user, PlaceOrderRequest request) {
        if (request == null || request.addressId() == null || request.paymentMethod() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "addressId and paymentMethod are required");
        }
        String method = request.paymentMethod().trim().toUpperCase();
        if (!ALLOWED_METHODS.contains(method)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "paymentMethod must be COD or FAKE_PREPAID");
        }

        Address address = addressRepository.findByIdAndUserId(request.addressId(), user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Address not found"));

        Cart cart = cartService.loadDetailedCart(user);
        CartResponse summary = cartService.buildResponse(cart);
        if (summary.items().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cart is empty");
        }

        for (CartItemDto item : summary.items()) {
            int updated = variantRepository.decrementStock(item.variantId(), item.quantity());
            if (updated == 0) {
                throw new ApiException(HttpStatus.CONFLICT, "Insufficient stock for " + item.title());
            }
        }

        boolean isCod = "COD".equals(method);

        Order order = new Order();
        order.setOrderNumber("LK-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase());
        order.setUser(user);
        order.setStatus(isCod ? "CONFIRMED" : "PLACED");
        order.setPaymentMethod(method);
        order.setPaymentStatus(isCod ? "COD_PENDING" : "PENDING");
        order.setMrpTotal(summary.mrpTotal());
        order.setSubtotal(summary.subtotal());
        order.setCouponCode(summary.couponCode());
        order.setCouponDiscount(summary.couponDiscount());
        order.setDeliveryFee(summary.deliveryFee());
        order.setPayableAmount(summary.payableAmount());
        order.setShipName(address.getName());
        order.setShipPhone(address.getPhone());
        order.setShipLine1(address.getLine1());
        order.setShipLine2(address.getLine2());
        order.setShipCity(address.getCity());
        order.setShipState(address.getState());
        order.setShipPincode(address.getPincode());

        for (CartItemDto ci : summary.items()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(ci.productId());
            oi.setVariantId(ci.variantId());
            oi.setTitle(ci.title());
            oi.setBrandName(ci.brandName());
            oi.setImageUrl(ci.imageUrl());
            oi.setLensPackageName(ci.lensPackageName());
            oi.setPowerType(ci.powerType());
            oi.setQuantity(ci.quantity());
            oi.setUnitMrp(ci.unitMrp());
            oi.setUnitPrice(ci.unitPrice().add(ci.lensPrice()).setScale(2, RoundingMode.HALF_UP));
            oi.setLineTotal(ci.lineTotal());
            order.getItems().add(oi);
        }

        Order savedOrder = orderRepository.save(order);

        Payment payment = new Payment();
        payment.setOrder(savedOrder);
        payment.setMethod(method);
        payment.setAmount(savedOrder.getPayableAmount());
        payment.setStatus(savedOrder.getPaymentStatus());
        paymentRepository.save(payment);

        cart.getItems().clear();
        cart.setCouponCode(null);
        cartRepository.save(cart);

        return OrderResponse.from(savedOrder, savedOrder.getItems());
    }

    @Transactional(readOnly = true)
    public OrderPageResponse listOrders(Long userId, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));

        Page<Order> result = orderRepository.findByUserIdOrderByPlacedAtDescIdDesc(
                userId, PageRequest.of(safePage, safeSize)
        );
        List<Long> orderIds = result.getContent().stream().map(Order::getId).toList();
        Map<Long, List<OrderItem>> itemsByOrder = new HashMap<>();
        if (!orderIds.isEmpty()) {
            for (OrderItem item : orderItemRepository.findByOrderIdInOrderByIdAsc(orderIds)) {
                itemsByOrder.computeIfAbsent(item.getOrder().getId(), k -> new ArrayList<>()).add(item);
            }
        }

        List<OrderResponse> content = result.getContent().stream()
                .map(o -> OrderResponse.from(o, itemsByOrder.getOrDefault(o.getId(), List.of())))
                .toList();

        return new OrderPageResponse(
                content,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
        return OrderResponse.from(order, order.getItems());
    }

    @Transactional
    public OrderResponse cancelOrder(Long userId, Long orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));

        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {
            throw new ApiException(HttpStatus.CONFLICT, "Order is already cancelled");
        }

        for (OrderItem item : order.getItems()) {
            variantRepository.incrementStock(item.getVariantId(), item.getQuantity());
        }

        order.setStatus("CANCELLED");
        Order saved = orderRepository.save(order);
        return OrderResponse.from(saved, saved.getItems());
    }
}
