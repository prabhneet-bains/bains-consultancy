package com.example.xml;

import jakarta.xml.bind.*;

import java.io.StringWriter;

/**
 * Utility class to convert {@link Order} objects into pretty‑printed XML strings.
 */
public class XmlPayloadBuilder {

    /**
     * Marshals the given {@link Order} into a UTF‑8 XML string.
     *
     * @param order the order to marshal; must not be {@code null}
     * @return XML representation of the order
     * @throws JAXBException if marshalling fails
     */
    public static String toXml(Order order) throws JAXBException {
        if (order == null) {
            throw new IllegalArgumentException("order must not be null");
        }

        JAXBContext ctx = JAXBContext.newInstance(Order.class);
        Marshaller marshaller = ctx.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, Boolean.TRUE);
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

        StringWriter sw = new StringWriter();
        marshaller.marshal(order, sw);
        return sw.toString();
    }
}
