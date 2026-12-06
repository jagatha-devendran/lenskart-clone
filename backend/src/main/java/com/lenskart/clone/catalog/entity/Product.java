package com.lenskart.clone.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
public class Product {

    @Id
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brand_id", nullable = false)
    private Brand brand;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "model_name", nullable = false, length = 200)
    private String modelName;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(length = 500)
    private String description;

    @Column(nullable = false, length = 40)
    private String classification;

    @Column(length = 80)
    private String type;

    @Column(name = "frame_shape", length = 40)
    private String frameShape;

    @Column(name = "frame_type", length = 40)
    private String frameType;

    @Column(name = "frame_material", length = 60)
    private String frameMaterial;

    @Column(name = "frame_colour", length = 60)
    private String frameColour;

    @Column(name = "frame_size_label", length = 20)
    private String frameSizeLabel;

    @Column(length = 20)
    private String gender;

    @Column(name = "is_plano", nullable = false)
    private Boolean isPlano = false;

    @Column(name = "purchase_count", nullable = false)
    private Integer purchaseCount = 0;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal mrp;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, precision = 3, scale = 2)
    private BigDecimal rating = BigDecimal.ZERO;

    @Column(name = "rating_count", nullable = false)
    private Integer ratingCount = 0;

    @Column(name = "image_url", nullable = false, length = 700)
    private String imageUrl;

    @Column(nullable = false, length = 400)
    private String url;

    @Column(name = "glb_url", length = 700)
    private String glbUrl;

    @Column(name = "scn_zip_url", length = 700)
    private String scnZipUrl;

    @Column(name = "original_glb_url", length = 700)
    private String originalGlbUrl;

    @Column(name = "powered_tryon_image_url", length = 700)
    private String poweredTryonImageUrl;

    @Column(name = "cl_usage", length = 120)
    private String clUsage;

    @Column(name = "cl_disposable_type", length = 80)
    private String clDisposableType;

    @Column(name = "cl_packaging", length = 80)
    private String clPackaging;

    @Column(name = "offer_name", length = 40)
    private String offerName;

    @Column(name = "is_complete", nullable = false)
    private Boolean isComplete = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @OrderBy("position ASC, id ASC")
    private List<ProductVariant> variants = new ArrayList<>();

    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    @OrderBy("position ASC, id ASC")
    private List<ProductImage> images = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Brand getBrand() {
        return brand;
    }

    public void setBrand(Brand brand) {
        this.brand = brand;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFrameShape() {
        return frameShape;
    }

    public void setFrameShape(String frameShape) {
        this.frameShape = frameShape;
    }

    public String getFrameType() {
        return frameType;
    }

    public void setFrameType(String frameType) {
        this.frameType = frameType;
    }

    public String getFrameMaterial() {
        return frameMaterial;
    }

    public void setFrameMaterial(String frameMaterial) {
        this.frameMaterial = frameMaterial;
    }

    public String getFrameColour() {
        return frameColour;
    }

    public void setFrameColour(String frameColour) {
        this.frameColour = frameColour;
    }

    public String getFrameSizeLabel() {
        return frameSizeLabel;
    }

    public void setFrameSizeLabel(String frameSizeLabel) {
        this.frameSizeLabel = frameSizeLabel;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Boolean getIsPlano() {
        return isPlano;
    }

    public void setIsPlano(Boolean isPlano) {
        this.isPlano = isPlano;
    }

    public Integer getPurchaseCount() {
        return purchaseCount;
    }

    public void setPurchaseCount(Integer purchaseCount) {
        this.purchaseCount = purchaseCount;
    }

    public BigDecimal getMrp() {
        return mrp;
    }

    public void setMrp(BigDecimal mrp) {
        this.mrp = mrp;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getRating() {
        return rating;
    }

    public void setRating(BigDecimal rating) {
        this.rating = rating;
    }

    public Integer getRatingCount() {
        return ratingCount;
    }

    public void setRatingCount(Integer ratingCount) {
        this.ratingCount = ratingCount;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getGlbUrl() {
        return glbUrl;
    }

    public void setGlbUrl(String glbUrl) {
        this.glbUrl = glbUrl;
    }

    public String getScnZipUrl() {
        return scnZipUrl;
    }

    public void setScnZipUrl(String scnZipUrl) {
        this.scnZipUrl = scnZipUrl;
    }

    public String getOriginalGlbUrl() {
        return originalGlbUrl;
    }

    public void setOriginalGlbUrl(String originalGlbUrl) {
        this.originalGlbUrl = originalGlbUrl;
    }

    public String getPoweredTryonImageUrl() {
        return poweredTryonImageUrl;
    }

    public void setPoweredTryonImageUrl(String poweredTryonImageUrl) {
        this.poweredTryonImageUrl = poweredTryonImageUrl;
    }

    public String getClUsage() {
        return clUsage;
    }

    public void setClUsage(String clUsage) {
        this.clUsage = clUsage;
    }

    public String getClDisposableType() {
        return clDisposableType;
    }

    public void setClDisposableType(String clDisposableType) {
        this.clDisposableType = clDisposableType;
    }

    public String getClPackaging() {
        return clPackaging;
    }

    public void setClPackaging(String clPackaging) {
        this.clPackaging = clPackaging;
    }

    public String getOfferName() {
        return offerName;
    }

    public void setOfferName(String offerName) {
        this.offerName = offerName;
    }

    public Boolean getIsComplete() {
        return isComplete;
    }

    public void setIsComplete(Boolean isComplete) {
        this.isComplete = isComplete;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<ProductVariant> variants) {
        this.variants = variants;
    }

    public List<ProductImage> getImages() {
        return images;
    }

    public void setImages(List<ProductImage> images) {
        this.images = images;
    }
}
