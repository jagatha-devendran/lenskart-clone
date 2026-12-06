package com.lenskart.clone.user.service;

import com.lenskart.clone.catalog.dto.ProductSummaryDto;
import com.lenskart.clone.catalog.entity.Product;
import com.lenskart.clone.catalog.repository.ProductRepository;
import com.lenskart.clone.catalog.service.CatalogService;
import com.lenskart.clone.user.config.ApiException;
import com.lenskart.clone.user.dto.WishlistResponse;
import com.lenskart.clone.user.entity.User;
import com.lenskart.clone.user.entity.WishlistItem;
import com.lenskart.clone.user.repository.WishlistItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class WishlistService {

    private final WishlistItemRepository wishlistRepository;
    private final ProductRepository productRepository;
    private final CatalogService catalogService;

    public WishlistService(
            WishlistItemRepository wishlistRepository,
            ProductRepository productRepository,
            CatalogService catalogService
    ) {
        this.wishlistRepository = wishlistRepository;
        this.productRepository = productRepository;
        this.catalogService = catalogService;
    }

    @Transactional(readOnly = true)
    public WishlistResponse getWishlist(Long userId) {
        List<WishlistItem> entries = wishlistRepository.findByUserIdOrderByCreatedAtDesc(userId);
        List<Product> products = entries.stream().map(WishlistItem::getProduct).toList();
        Set<Long> inStockIds = catalogService.loadInStockIds(products);

        List<ProductSummaryDto> items = products.stream()
                .map(p -> ProductSummaryDto.from(p, inStockIds.contains(p.getId())))
                .toList();
        return new WishlistResponse(items.size(), items);
    }

    @Transactional
    public WishlistResponse add(User user, Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        if (!wishlistRepository.existsByUserIdAndProductId(user.getId(), productId)) {
            WishlistItem item = new WishlistItem();
            item.setUser(user);
            item.setProduct(product);
            wishlistRepository.save(item);
        }
        return getWishlist(user.getId());
    }

    @Transactional
    public WishlistResponse remove(Long userId, Long productId) {
        wishlistRepository.deleteByUserIdAndProductId(userId, productId);
        return getWishlist(userId);
    }
}
