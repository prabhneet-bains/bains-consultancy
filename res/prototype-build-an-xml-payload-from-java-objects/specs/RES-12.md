Developer ticket created by the PM agent for RES-10 (https://bains-consultancy.atlassian.net/browse/RES-10)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/6783045/RES-10+Technical+Specification+-+Prototype+build+an+XML+payload+from+Java+objects
Repository folder: res/prototype-build-an-xml-payload-from-java-objects
Technical specification
# Technical Specification: RES-10 – Prototype: build an XML payload from Java objects  

## Objective  
Create a minimal, Maven‑managed Java 17 prototype that demonstrates converting a set of domain objects (Order, Customer, Item) into a well‑formed, pretty‑printed XML payload using Jakarta JAXB. Provide a runnable `Main` that prints the XML and a small JUnit 5 test suite verifying the conversion, especially the omission of `null` fields.

## Deliverable Type  
code  

## Functional Requirements  

1. **Model Classes** – Implement POJOs with JAXB annotations:  
   - `Order` with fields `orderId` (String), `orderDate` (java.time.LocalDate), `customer` (Customer), `items` (List<Item>).  
   - `Customer` with fields `name` (String) and `email` (String).  
   - `Item` with fields `sku` (String), `description` (String), `quantity` (int), `price` (java.math.BigDecimal).  

2. **Conversion Method** – Provide a class `XmlPayloadBuilder` exposing a static method  
   ```java
   public static String toXml(Order order) throws JAXBException
   ```  
   that returns a UTF‑8 XML `String` containing an XML declaration (`<?xml version="1.0" encoding="UTF-8"?>`) and is pretty‑printed (indentation).

3. **Mapping Rules** – JAXB mapping must satisfy:  
   - `orderId` is serialized as an **attribute** of the `<Order>` element.  
   - `items` are wrapped inside an `<Items>` element; each `Item` appears as a child `<Item>`.  
   - `orderDate` is formatted as ISO‑8601 (`yyyy-MM-dd`).  

4. **Null Handling** – Any field that is `null` (including `customer` or individual `Item` fields) must be omitted from the generated XML (no empty tags or attributes).

5. **Demo Application** – A `Main` class builds a sample `Order` (see **Assumptions**) and prints the XML returned by `XmlPayloadBuilder.toXml(...)` to `System.out`.

6. **Unit Tests** – Provide JUnit 5 tests that verify:  
   - The XML output matches the expected sample (including attribute placement, wrapper, date format, and pretty‑printing).  
   - When optional fields are set to `null`, the corresponding XML elements/attributes are absent.  

7. **Documentation** – A short `README.md` explaining how to build (`mvn clean package`), run the demo (`java -cp target/... Main`), and execute the tests (`mvn test`).

## Technical Approach  
- **Language**: Java 17  
- **Build System**: Maven (standard directory layout)  
- **XML Binding**: Jakarta JAXB (`jakarta.xml.bind:jakarta.xml.bind-api` + GlassFish implementation `org.glassfish.jaxb:jaxb-runtime`)  
- **Date Formatting**: JAXB `XmlAdapter` to convert `LocalDate` ↔ ISO‑8601 string.  
- **Pretty‑Printing**: Configure `Marshaller.JAXB_FORMATTED_OUTPUT` = `true`.  
- **Testing**: JUnit 5 (`org.junit.jupiter:junit-jupiter`).  
- **Project Structure**: All source files live under `res/prototype-build-an-xml-payload-from-java-objects/` following Maven conventions.

## Files To Produce  

- `pom.xml` – Maven descriptor with dependencies (Jakarta JAXB, JUnit 5) and Java 17 compiler settings.  
- `src/main/java/com/example/xml/Order.java` – JAXB‑annotated Order model.  
- `src/main/java/com/example/xml/Customer.java` – JAXB‑annotated Customer model.  
- `src/main/java/com/example/xml/Item.java` – JAXB‑annotated Item model.  
- `src/main/java/com/example/xml/LocalDateAdapter.java` – `XmlAdapter` for ISO‑8601 dates.  
- `src/main/java/com/example/xml/XmlPayloadBuilder.java` – Static `toXml(Order)` implementation.  
- `src/main/java/com/example/xml/Main.java` – Demo program that creates a sample Order and prints XML.  
- `src/test/java/com/example/xml/XmlPayloadBuilderTest.java` – JUnit 5 tests covering normal payload and null‑field omission.  
- `README.md` – Build/run instructions and brief description.

## Acceptance Criteria  

- [ ] `mvn test` completes with **all** tests passing.  
- [ ] Executing `Main` (`java -cp target/classes com.example.xml.Main`) prints XML that exactly matches the expected sample (including declaration, indentation, attribute placement, wrapper, and ISO‑8601 date).  
- [ ] A test case confirms that when optional fields (e.g., `Customer.email` or `Item.description`) are `null`, the generated XML does **not** contain the corresponding element or attribute.  
- [ ] `README.md` contains clear commands to build, run the demo, and run tests.  

## Assumptions  

1. **Sample Order Values** – The demo uses the following data (mirroring the “Expected output” snippet):  
   - `orderId = "2026-12-20"`  
   - `orderDate = LocalDate.of(2026, 12, 20)`  
   - `customer.name = "Jane Smith"`  
   - `customer.email = "jane@example.com"`  
   - One `Item` with `sku = "Widget"`, `description = null` (to demonstrate null omission), `quantity = 2`, `price = new BigDecimal("9.99")`.  

2. **Namespace** – No XML namespaces are required (out of scope).  

3. **Encoding** – The XML string is UTF‑8; the `Main` prints it to the console, which is assumed to support UTF‑8.  

4. **Packaging** – The prototype is not intended to be published as a library; a simple `jar` built by Maven is sufficient.  

5. **Error Handling** – `XmlPayloadBuilder.toXml` propagates `JAXBException`; the `Main` catches and prints the stack trace (acceptable for a prototype).  

6. **Formatting** – Indentation uses the default JAXB formatter (2‑space). The exact whitespace is verified in tests using XML comparison utilities that ignore insignificant whitespace.
