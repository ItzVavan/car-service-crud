package org.example.carservice.part.entity;

import jakarta.persistence.*;
import org.example.carservice.category.entity.PartCategory;

import java.math.BigDecimal;

/**
 * JPA-сущность запчасти на складе (таблица {@code parts}).
 */
@Entity
@Table(name = "parts")
public class Part {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "part_id")
    private Integer id;

    @Column(name = "article_oem", nullable = false, unique = true, length = 40)
    private String articleOem;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private PartCategory category;

    @Column(name = "part_name", nullable = false, length = 120)
    private String partName;

    @Column(name = "manufacturer_brand", nullable = false, length = 60)
    private String manufacturerBrand;

    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    public Part() {
    }

    public Part(String articleOem, PartCategory category, String partName,
                String manufacturerBrand, BigDecimal unitPrice, Integer stockQuantity) {
        this.articleOem = articleOem;
        this.category = category;
        this.partName = partName;
        this.manufacturerBrand = manufacturerBrand;
        this.unitPrice = unitPrice;
        this.stockQuantity = stockQuantity;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getArticleOem() {
        return articleOem;
    }

    public void setArticleOem(String articleOem) {
        this.articleOem = articleOem;
    }

    public PartCategory getCategory() {
        return category;
    }

    public void setCategory(PartCategory category) {
        this.category = category;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getManufacturerBrand() {
        return manufacturerBrand;
    }

    public void setManufacturerBrand(String manufacturerBrand) {
        this.manufacturerBrand = manufacturerBrand;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /** @return читаемая метка запчасти для списков выбора */
    public String getDisplayLabel() {
        return "[" + articleOem + "] " + partName + " (" + manufacturerBrand + ", " + unitPrice + " ₽)";
    }
}
