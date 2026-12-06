package com.lenskart.clone.catalog.controller;

import com.lenskart.clone.catalog.dto.CatalogFiltersResponse;
import com.lenskart.clone.catalog.dto.ProductDetailResponse;
import com.lenskart.clone.catalog.dto.ProductPageResponse;
import com.lenskart.clone.catalog.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CatalogService catalogService;

    public ProductController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping
    public ResponseEntity<ProductPageResponse> listProducts(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String categorySlug,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String frameType,
            @RequestParam(required = false) String frameShape,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "false") boolean onlyComplete,
            @RequestParam(defaultValue = "relevance") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(catalogService.listProducts(
                categoryId, categorySlug, q, brand, frameType, frameShape,
                gender, minPrice, maxPrice, onlyComplete, sort, page, size
        ));
    }

    @GetMapping("/filters")
    public ResponseEntity<CatalogFiltersResponse> getFilters(@RequestParam(required = false) Long categoryId) {
        return ResponseEntity.ok(catalogService.getFilters(categoryId));
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductDetailResponse> getProductDetail(@PathVariable Long productId) {
        return ResponseEntity.ok(catalogService.getProductDetail(productId));
    }
}
