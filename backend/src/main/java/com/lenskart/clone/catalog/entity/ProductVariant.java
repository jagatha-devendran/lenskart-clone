package com.lenskart.clone.catalog.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "product_variants")
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(length = 40)
    private String sku;

    @Column(length = 60)
    private String colour;

    @Column(name = "colour_code", length = 20)
    private String colourCode;

    @Column(name = "colour_id")
    private Long colourId;

    @Column(name = "colour_image_url", length = 700)
    private String colourImageUrl;

    @Column(name = "size_label", length = 20)
    private String sizeLabel;

    @Column(name = "frame_width_mm")
    private Short frameWidthMm;

    @Column(name = "lens_width_mm")
    private Short lensWidthMm;

    @Column(name = "bridge_mm")
    private Short bridgeMm;

    @Column(name = "temple_mm")
    private Short templeMm;

    @Column(nullable = false)
    private Integer stock = 10;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal mrp;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Short position = 0;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getColour() {
        return colour;
    }

    public void setColour(String colour) {
        this.colour = colour;
    }

    public String getColourCode() {
        return colourCode;
    }

    public void setColourCode(String colourCode) {
        this.colourCode = colourCode;
    }

    public Long getColourId() {
        return colourId;
    }

    public void setColourId(Long colourId) {
        this.colourId = colourId;
    }

    public String getColourImageUrl() {
        return colourImageUrl;
    }

    public void setColourImageUrl(String colourImageUrl) {
        this.colourImageUrl = colourImageUrl;
    }

    public String getSizeLabel() {
        return sizeLabel;
    }

    public void setSizeLabel(String sizeLabel) {
        this.sizeLabel = sizeLabel;
    }

    public Short getFrameWidthMm() {
        return frameWidthMm;
    }

    public void setFrameWidthMm(Short frameWidthMm) {
        this.frameWidthMm = frameWidthMm;
    }

    public Short getLensWidthMm() {
        return lensWidthMm;
    }

    public void setLensWidthMm(Short lensWidthMm) {
        this.lensWidthMm = lensWidthMm;
    }

    public Short getBridgeMm() {
        return bridgeMm;
    }

    public void setBridgeMm(Short bridgeMm) {
        this.bridgeMm = bridgeMm;
    }

    public Short getTempleMm() {
        return templeMm;
    }

    public void setTempleMm(Short templeMm) {
        this.templeMm = templeMm;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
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

    public Short getPosition() {
        return position;
    }

    public void setPosition(Short position) {
        this.position = position;
    }
}
