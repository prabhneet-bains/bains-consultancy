# XML Payload Prototype

A minimal Maven‑managed Java 17 prototype that demonstrates converting Java domain objects (`Order`, `Customer`, `Item`) into a pretty‑printed XML payload using Jakarta JAXB.

## Project Structure

```
res/prototype-build-an-xml-payload-from-java-objects/
├─ pom.xml
├─ src
│  ├─ main
│  │   └─ java/com/example/xml
│  │        ├─ Order.java
│  │        ├─ Customer.java
│  │        ├─ Item.java
│  │        ├─ LocalDateAdapter.java
│  │        ├─ XmlPayloadBuilder.java
│  │        └─ Main.java
│  └─ test
│       └─ java/com/example/xml
│            └─ XmlPayloadBuilderTest.java
└─ README.md
```

## Build

```bash
mvn clean package
```

This compiles the source, runs the tests, and creates a JAR in `target/`.

## Run the Demo

```bash
java -cp target/classes com.example.xml.Main
```

You should see an XML document printed to the console, e.g.:

```xml
<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Order orderId="2026-12-20">
  <orderDate>2026-12-20</orderDate>
  <customer>
    <name>Jane Smith</name>
    <email>jane@example.com</email>
  </customer>
  <Items>
    <Item>
      <sku>Widget</sku>
      <quantity>2</quantity>
      <price>9.99</price>
    </Item>
  </Items>
</Order>
```

## Run Tests

```bash
mvn test
```

All JUnit 5 tests should pass, confirming correct XML generation and proper omission of `null` fields.

## Notes

* **JAXB Mapping**
  * `orderId` is serialized as an attribute of `<Order>`.
  * `orderDate` uses an `XmlAdapter` to format `LocalDate` as `yyyy-MM-dd`.
  * `items` are wrapped inside an `<Items>` element.
  * Any `null` fields (including nested ones) are omitted from the output.

* **Java Version**: The project targets Java 17.

* **Dependencies**: Jakarta JAXB API + runtime, JUnit 5.

Enjoy experimenting with JAXB!
