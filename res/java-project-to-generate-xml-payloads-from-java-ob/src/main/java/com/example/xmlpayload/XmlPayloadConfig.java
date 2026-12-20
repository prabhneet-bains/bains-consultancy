package com.example.xmlpayload;

import java.nio.file.Path;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable configuration for XML payload generation.
 */
public final class XmlPayloadConfig {

    public enum NullHandling {
        OMIT,          // Do not output element/attribute
        EMPTY_ELEMENT, // Output empty element <tag/>
        NIL            // Output xsi:nil="true"
    }

    private final NullHandling nullHandling;
    private final boolean prettyPrint;
    private final Map<String, String> namespacePrefixMap; // prefix -> namespace URI
    private final Path xsdPath; // optional validation schema

    private XmlPayloadConfig(Builder builder) {
        this.nullHandling = builder.nullHandling;
        this.prettyPrint = builder.prettyPrint;
        this.namespacePrefixMap = Collections.unmodifiableMap(new HashMap<>(builder.namespacePrefixMap));
        this.xsdPath = builder.xsdPath;
    }

    public NullHandling getNullHandling() {
        return nullHandling;
    }

    public boolean isPrettyPrint() {
        return prettyPrint;
    }

    public Map<String, String> getNamespacePrefixMap() {
        return namespacePrefixMap;
    }

    public Path getXsdPath() {
        return xsdPath;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static final class Builder {
        private NullHandling nullHandling = NullHandling.OMIT;
        private boolean prettyPrint = false;
        private Map<String, String> namespacePrefixMap = new HashMap<>();
        private Path xsdPath = null;

        private Builder() {}

        public Builder nullHandling(NullHandling nullHandling) {
            this.nullHandling = Objects.requireNonNull(nullHandling);
            return this;
        }

        public Builder prettyPrint(boolean prettyPrint) {
            this.prettyPrint = prettyPrint;
            return this;
        }

        public Builder addNamespace(String prefix, String uri) {
            Objects.requireNonNull(prefix);
            Objects.requireNonNull(uri);
            this.namespacePrefixMap.put(prefix, uri);
            return this;
        }

        public Builder namespaceMap(Map<String, String> map) {
            this.namespacePrefixMap.clear();
            this.namespacePrefixMap.putAll(map);
            return this;
        }

        public Builder xsdPath(Path xsdPath) {
            this.xsdPath = xsdPath;
            return this;
        }

        public XmlPayloadConfig build() {
            return new XmlPayloadConfig(this);
        }
    }
}
