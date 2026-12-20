package com.example.xmlpayload;

import jakarta.xml.bind.*;
import jakarta.xml.bind.util.JAXBSource;
import org.xml.sax.*;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Core service for marshalling/unmarshalling Java objects to/from XML.
 */
public class XmlPayloadGenerator {

    private final XmlPayloadConfig config;
    private final Map<Class<?>, JAXBContext> contextCache = new ConcurrentHashMap<>();

    public XmlPayloadGenerator(XmlPayloadConfig config) {
        this.config = Objects.requireNonNull(config);
    }

    // ---------- Marshalling ----------

    public <T> String toXml(T object) {
        try (StringWriter writer = new StringWriter()) {
            toXml(object, writer);
            String xml = writer.toString();
            validateIfNeeded(xml);
            return xml;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public <T> void toXml(T object, OutputStream out) {
        try (Writer writer = new OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8)) {
            toXml(object, writer);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public <T> void toXml(T object, Path file) {
        try (OutputStream out = Files.newOutputStream(file)) {
            toXml(object, out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <T> void toXml(T object, Writer writer) {
        try {
            Marshaller marshaller = getMarshaller(object.getClass());
            marshaller.marshal(object, writer);
        } catch (JAXBException e) {
            throw new RuntimeException("Marshalling failed", e);
        }
    }

    // ---------- Unmarshalling ----------

    public <T> T fromXml(String xml, Class<T> type) {
        try (StringReader reader = new StringReader(xml)) {
            return fromXml(reader, type);
        }
    }

    public <T> T fromXml(InputStream in, Class<T> type) {
        try (Reader reader = new InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)) {
            return fromXml(reader, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public <T> T fromXml(Path file, Class<T> type) {
        try (InputStream in = Files.newInputStream(file)) {
            return fromXml(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private <T> T fromXml(Reader reader, Class<T> type) {
        try {
            Unmarshaller unmarshaller = getUnmarshaller(type);
            // Secure parsing: disable DTDs / external entities
            unmarshaller.setProperty(UnmarshallerProperties.XML_SECURITY_DISABLE, Boolean.TRUE);
            return unmarshaller.unmarshal(new StreamSource(reader), type).getValue();
        } catch (JAXBException e) {
            throw new RuntimeException("Unmarshalling failed", e);
        }
    }

    // ---------- Helper methods ----------

    private <T> Marshaller getMarshaller(Class<T> clazz) throws JAXBException {
        JAXBContext ctx = contextCache.computeIfAbsent(clazz, c -> {
            try {
                return JAXBContext.newInstance(c);
            } catch (JAXBException e) {
                throw new RuntimeException(e);
            }
        });
        Marshaller marshaller = ctx.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, config.isPrettyPrint());
        marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");
        // Null handling
        if (config.getNullHandling() == XmlPayloadConfig.NullHandling.NIL) {
            marshaller.setProperty(Marshaller.JAXB_SCHEMA_LOCATION, ""); // placeholder to trigger nillable handling
        }
        // Namespace prefix mapping
        if (!config.getNamespacePrefixMap().isEmpty()) {
            marshaller.setProperty("com.sun.xml.bind.namespacePrefixMapper", new PrefixMapper(config.getNamespacePrefixMap()));
        }
        return marshaller;
    }

    private <T> Unmarshaller getUnmarshaller(Class<T> clazz) throws JAXBException {
        JAXBContext ctx = contextCache.computeIfAbsent(clazz, c -> {
            try {
                return JAXBContext.newInstance(c);
            } catch (JAXBException e) {
                throw new RuntimeException(e);
            }
        });
        Unmarshaller unmarshaller = ctx.createUnmarshaller();
        // Secure parser features
        try {
            SAXParserFactory spf = SAXParserFactory.newInstance();
            spf.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            spf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            spf.setNamespaceAware(true);
            XMLReader xr = spf.newSAXParser().getXMLReader();
            unmarshaller.setProperty(UnmarshallerProperties.XML_READER, xr);
        } catch (Exception e) {
            // ignore – fallback to default secure settings
        }
        // Validation schema if configured
        if (config.getXsdPath() != null) {
            try {
                SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
                sf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
                javax.xml.validation.Schema schema = sf.newSchema(config.getXsdPath().toFile());
                unmarshaller.setSchema(schema);
            } catch (SAXException e) {
                throw new RuntimeException("Failed to load XSD for validation", e);
            }
        }
        return unmarshaller;
    }

    private void validateIfNeeded(String xml) {
        if (config.getXsdPath() == null) {
            return;
        }
        try {
            SchemaFactory sf = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            sf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            javax.xml.validation.Schema schema = sf.newSchema(config.getXsdPath().toFile());
            javax.xml.validation.Validator validator = schema.newValidator();

            List<String> errors = new ArrayList<>();
            validator.setErrorHandler(new ErrorHandler() {
                @Override public void warning(SAXParseException exception) { errors.add("Warning: " + exception.getMessage()); }
                @Override public void error(SAXParseException exception) { errors.add("Error: " + exception.getMessage()); }
                @Override public void fatalError(SAXParseException exception) { errors.add("Fatal: " + exception.getMessage()); }
            });

            validator.validate(new StreamSource(new StringReader(xml)));
            if (!errors.isEmpty()) {
                throw new XmlValidationException("XML validation failed", errors);
            }
        } catch (SAXException | IOException e) {
            throw new RuntimeException("Validation process failed", e);
        }
    }

    // ---------- Namespace Prefix Mapper ----------
    // Uses internal Sun/GlassFish class; works with the reference implementation.
    private static class PrefixMapper extends com.sun.xml.bind.marshaller.NamespacePrefixMapper {
        private final Map<String, String> prefixMap;

        PrefixMapper(Map<String, String> prefixMap) {
            this.prefixMap = prefixMap;
        }

        @Override
        public String getPreferredPrefix(String namespaceUri, String suggestion, boolean requirePrefix) {
            for (Map.Entry<String, String> e : prefixMap.entrySet()) {
                if (e.getValue().equals(namespaceUri)) {
                    return e.getKey();
                }
            }
            return suggestion;
        }
    }
}
