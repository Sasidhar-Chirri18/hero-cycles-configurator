package com.herocycles.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "configuration_items")
public class ConfigurationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "configuration_id", nullable = false)
    private BicycleConfiguration configuration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "component_id", nullable = false)
    private Component component;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "price_history_id")
    private PriceHistory priceHistory;

    @Column(name = "component_name_snapshot", nullable = false, length = 120)
    private String componentNameSnapshot;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type_snapshot", nullable = false, length = 30)
    private ComponentType componentTypeSnapshot;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(name = "line_total", nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BicycleConfiguration getConfiguration() { return configuration; }
    public void setConfiguration(BicycleConfiguration configuration) { this.configuration = configuration; }

    public Component getComponent() { return component; }
    public void setComponent(Component component) { this.component = component; }

    public PriceHistory getPriceHistory() { return priceHistory; }
    public void setPriceHistory(PriceHistory priceHistory) { this.priceHistory = priceHistory; }

    public String getComponentNameSnapshot() { return componentNameSnapshot; }
    public void setComponentNameSnapshot(String componentNameSnapshot) { this.componentNameSnapshot = componentNameSnapshot; }

    public ComponentType getComponentTypeSnapshot() { return componentTypeSnapshot; }
    public void setComponentTypeSnapshot(ComponentType componentTypeSnapshot) { this.componentTypeSnapshot = componentTypeSnapshot; }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public BigDecimal getLineTotal() { return lineTotal; }
    public void setLineTotal(BigDecimal lineTotal) { this.lineTotal = lineTotal; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
