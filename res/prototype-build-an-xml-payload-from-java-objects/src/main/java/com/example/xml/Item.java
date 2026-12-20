package com.example.xml;

import jakarta.xml.bind.annotation.*;

import java.math.BigDecimal;

@XmlAccessorType(XmlAccessType.FIELD)
public class Item {

    @XmlElement(name = "sku")
    private String sku;

    @XmlElement(name = "description")
    private String description;

    @XmlElement(name = "quantity")
    private int quantity;

    @XmlElement(name = "price")
    private BigDecimal price;

    // Default constructor required by JAXB
    public Item() {
    }

    public Item(String sku, String description, int quantity, BigDecimal price) {
        this.sku = sku;
        this.description = description;
        this.quantity = quantity;
        this.price = price;
    }

    // Getters and setters

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

	public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

	public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

	public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
