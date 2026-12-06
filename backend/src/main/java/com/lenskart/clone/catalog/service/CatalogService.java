package com.lenskart.clone.catalog.service;

import com.lenskart.clone.catalog.dto.*;
import com.lenskart.clone.catalog.entity.*;
import com.lenskart.clone.catalog.repository.*;
import com.lenskart.clone.user.config.ApiException;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CatalogService {

    private static final List<String> FRAME_POWER_TYPES = List.of(
            "zero_power", "single_vision", "progressive", "reading"
    );

    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository variantRepository;
    private final ProductImageRepository imageRepository;
    private final LensPackageRepository lensPackageRepository;
    private final FilterOptionRepository filterOptionRepository;
    private final PriceBucketRepository priceBucketRepository;
    private final ObjectMapper objectMapper;

    public CatalogService(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            ProductRepository productRepository,
            ProductVariantRepository variantRepository,
            ProductImageRepository imageRepository,
            LensPackageRepository lensPackageRepository,
            FilterOptionRepository filterOptionRepository,
            PriceBucketRepository priceBucketRepository,
            ObjectMapper objectMapper
    ) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.productRepository = productRepository;
        this.variantRepository = variantRepository;
        this.imageRepository = imageRepository;
        this.lensPackageRepository = lensPackageRepository;
        this.filterOptionRepository = filterOptionRepository;
        this.priceBucketRepository = priceBucketRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> listCategories() {
        return categoryRepository.findAllByOrderByIdAsc()
                .stream()
                .map(CategoryDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductPageResponse listProducts(
            Long categoryId,
            String categorySlug,
            String q,
            String brand,
            String frameType,
            String frameShape,
            String gender,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean onlyComplete,
            String sort,
            int page,
            int size
    ) {
        Long resolvedCategoryId = resolveCategoryId(categoryId, categorySlug);
        int safePage = Math.max(0, page);
        int safeSize = Math.min(50, Math.max(1, size));

        Pageable pageable = PageRequest.of(safePage, safeSize, resolveSort(sort));
        Specification<Product> spec = buildSpec(
                resolvedCategoryId, q, brand, frameType, frameShape, gender, minPrice, maxPrice, onlyComplete
        );

        Page<Product> result = productRepository.findAll(spec, pageable);
        Set<Long> inStockIds = loadInStockIds(result.getContent());

        List<ProductSummaryDto> items = result.getContent().stream()
                .map(p -> ProductSummaryDto.from(p, inStockIds.contains(p.getId())))
                .toList();

        return new ProductPageResponse(
                items,
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductDetail(Long productId) {
        Product product = productRepository.findDetailedById(productId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));

        List<String> images = imageRepository.findByProductIdOrderByPositionAscIdAsc(productId)
                .stream()
                .map(ProductImage::getImageUrl)
                .toList();
        if (images.isEmpty() && product.getImageUrl() != null && !product.getImageUrl().isBlank()) {
            images = List.of(product.getImageUrl());
        }

        List<ProductVariantDto> variants = variantRepository.findByProductIdOrderByPositionAscIdAsc(productId)
                .stream()
                .map(ProductVariantDto::from)
                .toList();

        List<String> powerTypes = isFrameClassification(product.getClassification())
                ? FRAME_POWER_TYPES
                : List.of();

        return new ProductDetailResponse(
                product.getId(),
                product.getBrand().getName(),
                product.getCategory().getId(),
                product.getTitle(),
                product.getDescription(),
                product.getClassification(),
                product.getType(),
                product.getFrameShape(),
                product.getFrameType(),
                product.getFrameMaterial(),
                product.getFrameColour(),
                product.getFrameSizeLabel(),
                product.getGender(),
                Boolean.TRUE.equals(product.getIsPlano()),
                product.getMrp(),
                product.getPrice(),
                product.getRating(),
                product.getRatingCount(),
                product.getImageUrl(),
                product.getGlbUrl(),
                product.getClUsage(),
                product.getClDisposableType(),
                product.getClPackaging(),
                images,
                variants,
                powerTypes
        );
    }

    @Transactional(readOnly = true)
    public CatalogFiltersResponse getFilters(Long categoryId) {
        List<CatalogFiltersResponse.BrandItem> brands = brandRepository.findAllByOrderByNameAsc()
                .stream()
                .map(b -> new CatalogFiltersResponse.BrandItem(b.getId(), b.getName()))
                .toList();

        List<CatalogFiltersResponse.PriceBucketItem> priceBuckets = priceBucketRepository.findAllByOrderByPositionAsc()
                .stream()
                .map(pb -> new CatalogFiltersResponse.PriceBucketItem(
                        pb.getId(), pb.getLabel(), pb.getMinPrice(), pb.getMaxPrice()
                ))
                .toList();

        List<FilterOption> rawOptions = categoryId != null
                ? filterOptionRepository.findByCategoryIdOrderByFilterIdAscPositionAsc(categoryId)
                : filterOptionRepository.findAllByOrderByFilterIdAscPositionAsc();

        Map<String, List<CatalogFiltersResponse.AttributeOption>> grouped = new LinkedHashMap<>();
        for (FilterOption opt : rawOptions) {
            grouped.computeIfAbsent(opt.getFilterId(), k -> new ArrayList<>())
                    .add(new CatalogFiltersResponse.AttributeOption(opt.getOptionId(), opt.getTitle(), opt.getMatchValue()));
        }

        List<CatalogFiltersResponse.AttributeGroup> attributes = grouped.entrySet().stream()
                .map(e -> new CatalogFiltersResponse.AttributeGroup(e.getKey(), e.getValue()))
                .toList();

        return new CatalogFiltersResponse(brands, priceBuckets, attributes);
    }

    @Transactional(readOnly = true)
    public List<LensPackageDto> listLensPackages(String frameType, String powerType) {
        String ft = normalize(frameType);
        String pt = normalize(powerType);
        return lensPackageRepository.findFiltered(ft, pt)
                .stream()
                .map(lp -> new LensPackageDto(
                        lp.getId(),
                        lp.getName(),
                        lp.getPowerType(),
                        lp.getFrameType(),
                        lp.getPrice(),
                        lp.getMrp(),
                        lp.getDescription(),
                        lp.getWarrantyMonths(),
                        parseFeatures(lp.getFeaturesJson()),
                        Boolean.TRUE.equals(lp.getIsRecommended())
                ))
                .toList();
    }

    public Set<Long> loadInStockIds(List<Product> products) {
        if (products.isEmpty()) {
            return Set.of();
        }
        List<Long> ids = products.stream().map(Product::getId).toList();
        return new HashSet<>(variantRepository.findInStockProductIds(ids));
    }

    public static boolean isFrameClassification(String classification) {
        return "eyeglasses".equalsIgnoreCase(classification) || "sunglasses".equalsIgnoreCase(classification);
    }

    private Long resolveCategoryId(Long categoryId, String categorySlug) {
        if (categoryId != null) {
            return categoryId;
        }
        if (categorySlug != null && !categorySlug.isBlank()) {
            return categoryRepository.findBySlug(categorySlug.trim())
                    .map(Category::getId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found: " + categorySlug));
        }
        return null;
    }

    private Specification<Product> buildSpec(
            Long categoryId,
            String q,
            String brand,
            String frameType,
            String frameShape,
            String gender,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            boolean onlyComplete
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (onlyComplete) {
                predicates.add(cb.isTrue(root.get("isComplete")));
            }
            if (q != null && !q.isBlank()) {
                String pattern = "%" + q.trim().toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("title")), pattern),
                        cb.like(cb.lower(root.get("modelName")), pattern),
                        cb.like(cb.lower(root.get("description")), pattern),
                        cb.like(cb.lower(root.get("brand").get("name")), pattern)
                ));
            }
            if (brand != null && !brand.isBlank()) {
                List<String> tokens = splitCsv(brand);
                List<Long> ids = new ArrayList<>();
                List<String> names = new ArrayList<>();
                for (String token : tokens) {
                    try {
                        ids.add(Long.parseLong(token));
                    } catch (NumberFormatException e) {
                        names.add(token.toLowerCase());
                    }
                }
                List<Predicate> brandPreds = new ArrayList<>();
                if (!ids.isEmpty()) {
                    brandPreds.add(root.get("brand").get("id").in(ids));
                }
                if (!names.isEmpty()) {
                    brandPreds.add(cb.lower(root.get("brand").get("name")).in(names));
                }
                if (!brandPreds.isEmpty()) {
                    predicates.add(cb.or(brandPreds.toArray(Predicate[]::new)));
                }
            }
            addCsvInPredicate(predicates, cb, root.get("frameType"), frameType);
            addCsvInPredicate(predicates, cb, root.get("frameShape"), frameShape);
            addCsvInPredicate(predicates, cb, root.get("gender"), gender);

            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static void addCsvInPredicate(
            List<Predicate> predicates,
            jakarta.persistence.criteria.CriteriaBuilder cb,
            jakarta.persistence.criteria.Path<String> path,
            String csv
    ) {
        if (csv == null || csv.isBlank()) {
            return;
        }
        List<String> values = splitCsv(csv).stream().map(String::toLowerCase).toList();
        if (!values.isEmpty()) {
            predicates.add(cb.lower(path).in(values));
        }
    }

    private static List<String> splitCsv(String csv) {
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    private static Sort resolveSort(String sort) {
        if (sort == null) {
            return Sort.by(
                    Sort.Order.desc("isComplete"),
                    Sort.Order.desc("purchaseCount"),
                    Sort.Order.asc("id")
            );
        }
        return switch (sort.trim().toLowerCase()) {
            case "best_sellers" -> Sort.by(Sort.Order.desc("purchaseCount"), Sort.Order.asc("id"));
            case "price_asc", "low_price" -> Sort.by(Sort.Order.asc("price"), Sort.Order.asc("id"));
            case "price_desc", "high_price" -> Sort.by(Sort.Order.desc("price"), Sort.Order.asc("id"));
            case "rating" -> Sort.by(Sort.Order.desc("rating"), Sort.Order.desc("ratingCount"));
            default -> Sort.by(
                    Sort.Order.desc("isComplete"),
                    Sort.Order.desc("purchaseCount"),
                    Sort.Order.asc("id")
            );
        };
    }

    private List<String> parseFeatures(String featuresJson) {
        if (featuresJson == null || featuresJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(featuresJson, new TypeReference<>() {});
        } catch (Exception ex) {
            return List.of();
        }
    }

    private static String normalize(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
