package com.lenskart.clone.cart.Service;

import com.lenskart.clone.cart.dto.AddCartItemRequest;
import com.lenskart.clone.cart.dto.CartItemDto;
import com.lenskart.clone.cart.dto.CartResponse;
import com.lenskart.clone.cart.dto.UpdateCartItemRequest;
import com.lenskart.clone.cart.entity.Cart;
import com.lenskart.clone.cart.entity.CartItem;
import com.lenskart.clone.cart.repository.CartItemRepository;
import com.lenskart.clone.cart.repository.CartRepository;
import com.lenskart.clone.catalog.entity.LensPackage;
import com.lenskart.clone.catalog.entity.Product;
import com.lenskart.clone.catalog.entity.ProductVariant;
import com.lenskart.clone.catalog.repository.LensPackageRepository;
import com.lenskart.clone.catalog.repository.ProductRepository;
import com.lenskart.clone.catalog.repository.ProductVariantRepository;
import com.lenskart.clone.catalog.service.CatalogService;
import com.lenskart.clone.coupon.service.CouponService;
import com.lenskart.clone.user.config.ApiException;
import com.lenskart.clone.user.entity.User;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {

    private static final int MAX_ITEM_QTY = 10;

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final LensPackageRepository lensPackageRepository;
    private final CouponService couponService;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            LensPackageRepository lensPackageRepository,
            CouponService couponService
    ) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.lensPackageRepository = lensPackageRepository;
        this.couponService = couponService;
    }

    @Transactional
    public CartResponse getCart(User user) {
        Cart cart = getOrCreateCart(user);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse addItem(User user, AddCartItemRequest request) {
        if (request == null || request.productId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "productId is required");
        }
        int qtyToAdd = request.quantity() == null ? 1 : request.quantity();
        if (qtyToAdd < 1 || qtyToAdd > MAX_ITEM_QTY) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "quantity must be between 1 and " + MAX_ITEM_QTY);
        }

        Product product = productRepository.findDetailedById(request.productId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        ProductVariant variant = resolveVariant(product.getId(), request.variantId());
        LensPackage lensPackage = resolveLensPackage(product, request.lensPackageId());

        Cart cart = getOrCreateCart(user);

        Optional<CartItem> existing = (lensPackage == null)
                ? cartItemRepository.findExistingWithoutPackage(cart.getId(), product.getId(), variant.getId())
                : cartItemRepository.findByCartIdAndProductIdAndVariantIdAndLensPackageId(
                        cart.getId(), product.getId(), variant.getId(), lensPackage.getId()
                );

        int newQty = existing.map(ci -> ci.getQuantity() + qtyToAdd).orElse(qtyToAdd);
        if (newQty > MAX_ITEM_QTY) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Maximum quantity per item is " + MAX_ITEM_QTY);
        }
        if (variant.getStock() < newQty) {
            throw new ApiException(HttpStatus.CONFLICT, "Insufficient stock for selected variant");
        }

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(newQty);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setVariant(variant);
            item.setLensPackage(lensPackage);
            item.setQuantity(newQty);
            cart.getItems().add(item);
            cartItemRepository.save(item);
        }

        return buildResponse(loadDetailedCart(user));
    }

    @Transactional
    public CartResponse updateItem(User user, Long cartItemId, UpdateCartItemRequest request) {
        if (request == null || request.quantity() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "quantity is required");
        }
        int qty = request.quantity();
        if (qty < 1 || qty > MAX_ITEM_QTY) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "quantity must be between 1 and " + MAX_ITEM_QTY);
        }

        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found"));

        if (item.getVariant().getStock() < qty) {
            throw new ApiException(HttpStatus.CONFLICT, "Insufficient stock for selected variant");
        }

        item.setQuantity(qty);
        cartItemRepository.save(item);
        return buildResponse(loadDetailedCart(user));
    }

    @Transactional
    public CartResponse removeItem(User user, Long cartItemId) {
        CartItem item = cartItemRepository.findByIdAndCartUserId(cartItemId, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart item not found"));

        Cart cart = item.getCart();
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return buildResponse(loadDetailedCart(user));
    }

    @Transactional
    public CartResponse clearCart(User user) {
        Cart cart = getOrCreateCart(user);
        cart.getItems().clear();
        cart.setCouponCode(null);
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse applyCoupon(User user, String code) {
        Cart cart = loadDetailedCart(user);
        if (cart.getItems().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot apply coupon to an empty cart");
        }
        BigDecimal subtotal = computeSubtotal(cart);
        CouponService.CouponValidationResult result = couponService.validateAndCompute(code, subtotal);
        cart.setCouponCode(result.code());
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public CartResponse removeCoupon(User user) {
        Cart cart = loadDetailedCart(user);
        cart.setCouponCode(null);
        cartRepository.save(cart);
        return buildResponse(cart);
    }

    @Transactional
    public Cart getOrCreateCart(User user) {
        return cartRepository.findDetailedByUserId(user.getId())
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }

    public Cart loadDetailedCart(User user) {
        return getOrCreateCart(user);
    }

    public CartResponse buildResponse(Cart cart) {
        List<CartItemDto> itemDtos = cart.getItems().stream().map(this::toItemDto).toList();

        BigDecimal mrpTotal = BigDecimal.ZERO;
        BigDecimal subtotal = BigDecimal.ZERO;
        int itemCount = 0;

        for (CartItemDto dto : itemDtos) {
            BigDecimal qty = BigDecimal.valueOf(dto.quantity());
            mrpTotal = mrpTotal.add(dto.unitMrp().multiply(qty));
            subtotal = subtotal.add(dto.lineTotal());
            itemCount += dto.quantity();
        }

        mrpTotal = mrpTotal.setScale(2, RoundingMode.HALF_UP);
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        String activeCoupon = cart.getCouponCode();
        BigDecimal couponDiscount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (activeCoupon != null && !activeCoupon.isBlank()) {
            if (itemDtos.isEmpty()) {
                cart.setCouponCode(null);
                activeCoupon = null;
            } else {
                try {
                    CouponService.CouponValidationResult res = couponService.validateAndCompute(activeCoupon, subtotal);
                    activeCoupon = res.code();
                    couponDiscount = res.discount();
                } catch (ApiException ex) {
                    cart.setCouponCode(null);
                    activeCoupon = null;
                }
            }
        }

        BigDecimal deliveryFee = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal payableAmount = subtotal.subtract(couponDiscount).add(deliveryFee)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        return new CartResponse(
                cart.getId(),
                itemDtos,
                activeCoupon,
                mrpTotal,
                subtotal,
                couponDiscount,
                deliveryFee,
                payableAmount,
                itemCount
        );
    }

    private BigDecimal computeSubtotal(Cart cart) {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (CartItem item : cart.getItems()) {
            BigDecimal unitPrice = item.getVariant().getPrice();
            BigDecimal lensPrice = item.getLensPackage() != null ? item.getLensPackage().getPrice() : BigDecimal.ZERO;
            subtotal = subtotal.add(unitPrice.add(lensPrice).multiply(BigDecimal.valueOf(item.getQuantity())));
        }
        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    private CartItemDto toItemDto(CartItem item) {
        Product p = item.getProduct();
        ProductVariant v = item.getVariant();
        LensPackage lp = item.getLensPackage();

        BigDecimal lensPrice = lp != null ? lp.getPrice() : BigDecimal.ZERO;
        BigDecimal lensMrp = lp != null ? lp.getMrp() : BigDecimal.ZERO;
        BigDecimal unitMrp = v.getMrp().add(lensMrp).setScale(2, RoundingMode.HALF_UP);
        BigDecimal unitPrice = v.getPrice().setScale(2, RoundingMode.HALF_UP);
        BigDecimal lineTotal = unitPrice.add(lensPrice)
                .multiply(BigDecimal.valueOf(item.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);

        return new CartItemDto(
                item.getId(),
                p.getId(),
                v.getId(),
                p.getTitle(),
                p.getBrand().getName(),
                p.getImageUrl(),
                v.getColour(),
                v.getSizeLabel(),
                lp != null ? lp.getId() : null,
                lp != null ? lp.getName() : null,
                lp != null ? lp.getPowerType() : null,
                item.getQuantity(),
                unitMrp,
                unitPrice,
                lensPrice.setScale(2, RoundingMode.HALF_UP),
                lineTotal
        );
    }

    private ProductVariant resolveVariant(Long productId, Long variantId) {
        if (variantId != null) {
            return variantRepository.findByIdAndProductId(variantId, productId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product variant not found"));
        }
        return variantRepository.findByProductIdOrderByPositionAscIdAsc(productId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No variants available for product"));
    }

    private LensPackage resolveLensPackage(Product product, String lensPackageId) {
        boolean isFrame = CatalogService.isFrameClassification(product.getClassification());
        if (isFrame) {
            if (lensPackageId == null || lensPackageId.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "lensPackageId is required for frames");
            }
            return lensPackageRepository.findById(lensPackageId.trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Invalid lensPackageId"));
        }
        if (lensPackageId != null && !lensPackageId.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "lensPackageId is not applicable for contact lenses");
        }
        return null;
    }
}
