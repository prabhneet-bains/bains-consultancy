package com.example.xml;

import jakarta.xml.bind.JAXBException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class XmlPayloadBuilderTest {

    @Test
    void testFullPayloadMatchesExpected() throws JAXBException {
        Order order = buildOrderWithAllFields();

        String xml = XmlPayloadBuilder.toXml(order);

        String expected =
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n" +
                "<Order orderId=\"2026-12-20\">\n" +
                "  <orderDate>2026-12-20</orderDate>\n" +
                "  <customer>\n" +
                "    <name>Jane Smith</name>\n" +
                "    <email>jane@example.com</email>\n" +
                "  </customer>\n" +
                "  <Items>\n" +
                "    <Item>\n" +
                "      <sku>Widget</sku>\n" +
                "      <quantity>2</quantity>\n" +
                "      <price>9.99</price>\n" +
                "    </Item>\n" +
                "  </Items>\n" +
                "</Order>\n";

        assertEquals(expected, xml);
    }

    @Test
    void testNullOptionalFieldsAreOmitted() throws JAXBException {
        // Build order where customer email and item description are null
        Customer customer = new Customer("Jane Smith", null);
        Item item = new Item("Widget", null, 2, new BigDecimal("9.99"));
        Order order = new Order();
        order.setOrderId("2026-12-20");
        order.setOrderDate(LocalDate.of(2026, 12, 20));
        order.setCustomer(customer);
        order.setItems(Collections.singletonList(item));

        String xml = XmlPayloadBuilder.toXml(order);

        // Email element should be absent
        assertFalse(xml.contains("<email>"));
        // Description element should be absent
        assertFalse(xml.contains("<description>"));
        // Ensure other required parts are present
        assertTrue(xml.contains("orderId=\"2026-12-20\""));
        assertTrue(xml.contains("<orderDate>2026-12-20</orderDate>"));
    }

    private Order buildOrderWithAllFields() {
        Customer customer = new Customer("Jane Smith", "jane@example.com");
        Item item = new Item("Widget", null, 2, new BigDecimal("9.99"));
        Order order = new Order();
        order.setOrderId("2026-12-20");
        order.setOrderDate(LocalDate.of(2026, 12, 20));
        order.setCustomer(customer);
        order.setItems(Collections.singletonList(item));
        return order;
    }
}
