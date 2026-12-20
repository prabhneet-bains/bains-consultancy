package com.example.xml;

import jakarta.xml.bind.JAXBException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

/**
 * Demo application that builds a sample {@link Order} and prints its XML representation.
 */
public class Main {
    public static void main(String[] args) {
        Order sampleOrder = createSampleOrder();

        try {
            String xml = XmlPayloadBuilder.toXml(sampleOrder);
            System.out.println(xml);
        } catch (JAXBException e) {
            e.printStackTrace();
        }
    }

    private static Order createSampleOrder() {
        Customer customer = new Customer("Jane Smith", "jane@example.com");

        Item item = new Item(
                "Widget",
                null,                     // description is null to demonstrate omission
                2,
                new BigDecimal("9.99")
        );

        Order order = new Order();
        order.setOrderId("2026-12-20");
        order.setOrderDate(LocalDate.of(2026, 12, 20));
        order.setCustomer(customer);
        order.setItems(Collections.singletonList(item));

        return order;
    }
}
