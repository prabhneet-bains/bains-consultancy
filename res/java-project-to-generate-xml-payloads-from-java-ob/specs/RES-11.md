Developer ticket created by the PM agent for RES-9 (https://bains-consultancy.atlassian.net/browse/RES-9)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/6783023/RES-9+Technical+Specification+-+Java+project+to+generate+XML+payloads+from+Java+objects
Repository folder: res/java-project-to-generate-xml-payloads-from-java-ob
Technical specification
# Technical Specification: RES-9 – Java project to generate XML payloads from Java objects  

## Objective  
Create a lightweight, Maven‑based Java 17 library that can **marshal** POJOs to well‑formed, XSD‑valid XML strings (or streams/files) and optionally **unmarshal** XML back to POJOs. The library must support custom element/attribute names, namespaces, data‑type formatting, configurable null handling, and pretty‑print/compact output. A complete end‑to‑end sample (Order payload) with unit tests and documentation is required.

## Deliverable Type  
code  

## Functional Requirements  

1. **FR1 – Model classes**  
   - Provide example domain model classes (`Order`, `Customer`, `Item`) that demonstrate nested objects, collections, optional fields, attributes, and element values.  
   - All model classes must be annotated for JAXB mapping.

2. **FR2 – Marshal to XML**  
   - Implement a service method `String toXml(T object)` that returns the XML string.  
   - Overloads `void toXml(T object, OutputStream out)` and `void toXml(T object, Path file)` must also be provided.

3. **FR3 – Element & attribute mapping**  
   - Field‑to‑XML mapping is driven by JAXB annotations (`@XmlElement`, `@XmlAttribute`, `@XmlElementWrapper`, `@XmlElementRef`).  
   - Custom XML names differing from Java field names are supported via annotation `name` attribute.

4. **FR4 – Namespaces**  
   - Support a default namespace and any number of prefixed namespaces defined via `@XmlSchema` and `@XmlElement(namespace=…)`.  
   - Namespace prefixes are configurable through a `Map<String,String>` supplied to the generator.

5. **FR5 – Data types**  
   - Dates & times are formatted as ISO‑8601 (`java.time` types).  
   - `BigDecimal`, `Boolean`, and `Enum` values are marshalled using their standard string representations.

6. **FR6 – Null handling**  
   - Configurable via `XmlPayloadConfig.NullHandling` (`OMIT`, `EMPTY_ELEMENT`, `NIL`).  
   - Default: `OMIT` (null fields are omitted).

7. **FR7 – Formatting**  
   - Configurable pretty‑print (`true`/`false`).  
   - XML declaration (`<?xml version="1.0" encoding="UTF-8"?>`) is always emitted.  
   - UTF‑8 encoding is enforced.

8. **FR8 – XSD validation**  
   - Optional validation against a supplied XSD (`Path xsdPath`).  
   - Validation errors are collected and returned as a `List<String>`; if validation fails, `toXml` throws `XmlValidationException` with the error list.

9. **FR9 – Unmarshal (optional but implemented)**  
   - Provide `T fromXml(String xml, Class<T> type)` and overloads for `InputStream`/`Path`.  
   - Secure parser configuration disables external entities (prevents XXE).

10. **FR10 – Generate classes from XSD (out of scope for this iteration)**  

11. **FR11 – Sample payload**  
    - Include a runnable `SampleMain` that creates an `Order` instance, marshals it, validates against `schema.xsd`, prints the XML, and optionally unmarshals it back.

## Technical Approach  

| Aspect | Choice |
|--------|--------|
| **Language** | Java 17 |
| **Build tool** | Maven 3.9+ |
| **XML binding** | Jakarta JAXB (`jakarta.xml.bind:jakarta.xml.bind-api` + `org.glassfish.jaxb:jaxb-runtime`) |
| **Validation** | `javax.xml.validation.SchemaFactory` (XSD) |
| **Testing** | JUnit 5, XMLUnit 2 |
| **Project structure** | Standard Maven layout (`src/main/java`, `src/main/resources`, `src/test/java`) |
| **Packaging** | Library JAR (`java-xml-payload-generator.jar`) |
| **Configuration** | Immutable `XmlPayloadConfig` built via builder pattern. |
| **Thread‑safety** | `JAXBContext` and `Marshaller`/`Unmarshaller` are cached per class type and reused (thread‑safe after initialization). |
| **Security** | `XMLInputFactory`/`SAXParserFactory` configured with `setFeature("http://apache.org/xml/features/disallow-doctype-decl", true)` and related XXE protections. |

## Files To Produce  

- `pom.xml` – Maven project descriptor with dependencies (JAXB, JUnit5, XMLUnit).  
- `src/main/java/com/example/xmlpayload/XmlPayloadConfig.java` – Immutable config holder (null handling, pretty print, namespaces, XSD path).  
- `src/main/java/com/example/xmlpayload/XmlPayloadGenerator.java` – Core service with marshal/unmarshal methods, validation, and caching logic.  
- `src/main/java/com/example/xmlpayload/XmlValidationException.java` – Runtime exception carrying validation error details.  
- `src/main/java/com/example/xmlpayload/model/Order.java` – Sample root model class (annotated).  
- `src/main/java/com/example/xmlpayload/model/Customer.java` – Nested model.  
- `src/main/java/com/example/xmlpayload/model/Item.java` – Collection element model.  
- `src/main/java/com/example/xmlpayload/SampleMain.java` – Demo `main` that builds a sample `Order`, marshals, validates, prints, and unmarshals.  
- `src/main/resources/schema.xsd` – Minimal XSD that matches the sample payload.  
- `src/test/java/com/example/xmlpayload/XmlPayloadGeneratorTest.java` – JUnit5 tests covering marshalling, null handling, namespace handling, validation success/failure, and unmarshalling.  
- `src/test/resources/expected-order.xml` – Expected XML string for the sample payload (pretty‑printed).  
- `README.md` – Project overview, build instructions, usage examples, how to add new payload models, and configuration guide.

## Acceptance Criteria  

- [ ] `mvn clean package` succeeds and produces a JAR.  
- [ ] `SampleMain` runs without errors and prints XML that **exactly matches** `expected-order.xml`.  
- [ ] Generated XML validates against `schema.xsd`; validation errors are reported clearly if mismatched.  
- [ ] Null fields are omitted (default) and can be switched to `EMPTY_ELEMENT`/`NIL` via config – verified by unit tests.  
- [ ] Dates are formatted as ISO‑8601, enums as their `name()`, and numbers retain precision.  
- [ ] Namespace declarations (default and prefixed) appear as configured.  
- [ ] Pretty‑print flag toggles between indented and compact output (tested).  
- [ ] Unmarshalling reproduces the original Java object graph (equals check).  
- [ ] All unit tests (`mvn test`) pass.  
- [ ] README contains clear steps to build, run the sample, add a new model, and adjust configuration.  

## Assumptions  

1. **XSD availability** – A sample XSD (`schema.xsd`) is provided in the repository; the generator will use this file for validation.  
2. **Library scope** – The deliverable is a reusable library, not a Spring Boot service or REST endpoint.  
3. **Null handling** – Default behavior is to omit null elements; the configuration API allows the other two modes.  
4. **Namespace rules** – No special target‑system constraints are known; generic default and prefixed namespaces are sufficient.  
5. **Build tool** – Maven is chosen (the Confluence page listed Maven or Gradle).  
6. **XML library** – Jakarta JAXB is preferred per non‑functional requirements; Jackson XML is not used.  
7. **Performance** – Caching of `JAXBContext` per class type satisfies “handle several MB payloads”.  
8. **Security** – Only standard secure parser settings are applied; no additional security requirements were specified.
