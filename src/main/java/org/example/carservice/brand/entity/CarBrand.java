package org.example.carservice.brand.entity;

import jakarta.persistence.*;

/**
 * JPA-сущность марки автомобиля (таблица {@code car_brands}).
 */
@Entity
@Table(name = "car_brands")
public class CarBrand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "brand_id")
    private Integer id;

    @Column(name = "brand_name", nullable = false, unique = true, length = 50)
    private String brandName;

    @Column(name = "country_origin", nullable = false, length = 50)
    private String countryOrigin;

    /** Конструктор по умолчанию, требуемый JPA. */
    public CarBrand() {
    }

    /**
     * Создаёт марку автомобиля.
     *
     * @param brandName название марки
     * @param countryOrigin страна происхождения
     */
    public CarBrand(String brandName, String countryOrigin) {
        this.brandName = brandName;
        this.countryOrigin = countryOrigin;
    }

    /** @return идентификатор марки */
    public Integer getId() {
        return id;
    }

    /** @param id идентификатор марки */
    public void setId(Integer id) {
        this.id = id;
    }

    /** @return название марки */
    public String getBrandName() {
        return brandName;
    }

    /** @param brandName название марки */
    public void setBrandName(String brandName) {
        this.brandName = brandName;
    }

    /** @return страна происхождения */
    public String getCountryOrigin() {
        return countryOrigin;
    }

    /** @param countryOrigin страна происхождения */
    public void setCountryOrigin(String countryOrigin) {
        this.countryOrigin = countryOrigin;
    }
}
