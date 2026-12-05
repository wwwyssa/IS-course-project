package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "services", schema = "public")
public class AdditionalService {
    /** Колонка {@code service_id}; NOT NULL в БД. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "service_id", nullable = false, updatable = false)
    private Integer serviceId;

    /** Колонка {@code name}; NOT NULL в БД. */
    @Column(name = "name", nullable = false, length = 150)
    private String name;

    /** Колонка {@code price}; NOT NULL в БД. */
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    public AdditionalService() {
    }

    public AdditionalService(
            Integer serviceId,
            String name,
            BigDecimal price
    ) {
        this.serviceId = serviceId;
        this.name = name;
        this.price = price;
    }

    public Integer getServiceId() {
        return serviceId;
    }

    public void setServiceId(Integer serviceId) {
        this.serviceId = serviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
