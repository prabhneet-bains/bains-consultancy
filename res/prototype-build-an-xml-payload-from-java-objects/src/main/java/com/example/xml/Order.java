package com.example.xml;

import jakarta.xml.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "Order")
@XmlAccessorType(XmlAccessType.FIELD)
public class Order {

    @XmlAttribute(name = "orderId")
    private String orderId;

    @XmlElement(name = "orderDate")
    @XmlJavaTypeAdapter(LocalDateAdapter.class)
    private LocalDate orderDate;

    @XmlElement(name = "customer")
    private Customer customer;

    @XmlElementWrapper(name = "Items")
    @XmlElement(name = "Item")
    private List<Item> items = new ArrayList<>();

    // Default constructor required by JAXB
    public Order() {
    }

    public Order(String orderId, LocalDate orderDate, Customer customer, List<Item> items) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.customer = customer;
        if (items != null) {
            this.items = items;
        }
    }

    // Getters and setters

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public LocalDate getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDate orderDate) {
        this.orderDate = orderDate;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public List<Item> getItems() {
        return items;
    }

    public void setItems(List<Item> items) {
        this.items = items;
    }
}
