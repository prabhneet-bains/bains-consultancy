Developer ticket created by the PM agent for RES-3 (https://bains-consultancy.atlassian.net/browse/RES-3)
Technical specification (Confluence): https://bains-consultancy.atlassian.net/wiki/spaces/CS/pages/5603329/RES-3+Technical+Specification+-+POC+and+documentation+Spring+Boot+to+MuleSoft+code+conversion+using+AI
Repository folder: res/poc-and-documentation-spring-boot-to-mulesoft-code
Technical specification
# Technical Specification: RES-3 – POC and documentation: Spring Boot to MuleSoft code conversion using AI  

## Objective  
Create a lightweight proof‑of‑concept (POC) that demonstrates automated conversion of a representative Spring Boot 3.x service (Java 17) into a Mule 4 application using large‑language‑model (LLM) assistance. The POC must ingest a Spring Boot project, produce an inventory, generate Mule artefacts (flows, DataWeave scripts, API spec, MUnit tests), build the result with Maven, retry on build failures, and output detailed conversion and execution logs. Accompany the code with concise documentation that a MuleSoft developer can follow to run the conversion and evaluate the results.

## Deliverable Type  
proof-of-concept (code) + documentation  

## Functional Requirements  

1. **Project Ingestion**  
   - Accept a local **zip file** or a **Git HTTPS URL** pointing at a Spring Boot Maven project.  
   - Validate that the project compiles with `mvn -B test` before conversion.  

2. **Inventory Generation**  
   - Parse the source code (using JavaParser or similar) to list:  
     - REST controllers & endpoints (HTTP method, path, parameters)  
     - Service beans and business methods  
     - Outbound REST calls, DB repositories, scheduled jobs, message listeners, exception handlers, configuration properties, validation annotations, DTOs, and test classes.  
   - Emit `inventory-report.json` (pretty‑printed) in the output root.  

3. **Secret Scrubbing**  
   - Detect `application.yml`/`application-*.yml` entries marked as secrets (e.g., keys containing `password`, `secret`, `token`).  
   - Replace secret values with the placeholder `{{SECRET}}` before any data is sent to an LLM.  

4. **AI‑Driven Conversion**  
   - For each source file, construct a prompt that includes:  
     - The file content (with secrets scrubbed)  
     - A **mapping guide** (template `templates/mapping_guide.txt`) describing deterministic mappings (e.g., `@RestController → HTTP Listener + APIkit`)  
     - Example snippets for each construct type.  
   - Call **two LLM providers** (configurable, default: OpenAI gpt‑4o and Anthropic claude‑3‑sonnet) and capture the model name, version, and token usage.  
   - Receive Mule XML/DataWeave output and write it to the appropriate location in the generated Mule project.  

5. **Mule Project Assembly**  
   - Render `pom.xml` and `mule-artifact.json` from Jinja2 templates (`templates/pom.xml.j2`, `templates/mule-artifact.json.j2`).  
   - Create the standard Mule directory layout:  

     ```
     output/
       pom.xml
       mule-artifact.json
       src/main/mule/   (flows, sub‑flows, APIkit router)
       src/main/resources/   (configuration files, .dwl modules, secure‑properties.yml)
       src/test/munit/   (generated MUnit suites)
     ```  

6. **API Specification Generation**  
   - Synthesize an OpenAPI 3 document (`api-spec.yaml`) from the controller inventory.  
   - Include it in `src/main/mule` and reference it via APIkit router configuration.  

7. **MUnit Test Generation**  
   - For each Spring Boot test class, generate a corresponding MUnit suite that mocks outbound HTTP, DB, and messaging connectors.  
   - Place suites under `src/test/munit`.  

8. **Build & Self‑Check Loop**  
   - Execute `mvn -B clean verify` inside the generated project.  
   - If the build or any MUnit test fails, capture the error output, append it to the original prompt, and re‑invoke the LLM **up to 3 times**.  
   - After the final attempt, mark the component as **low confidence** and insert a `TODO` comment in the generated artefact.  

9. **Conversion Report**  
   - Produce `conversion-report.json` containing, for each source file:  
     - Source → generated Mule artefact path(s)  
     - Confidence level (`high`, `medium`, `low`)  
     - List of unmapped constructs (if any)  
     - Number of AI retry attempts  
   - Ensure **no construct is omitted silently**; every item from the inventory must appear in the report.  

10. **Logging & Cost Tracking**  
    - Write a run‑level log file `run.log` that records:  
      - Timestamp, input source (zip or git URL)  
      - Model name, version, prompt hash, token count, estimated cost (using provider pricing)  
      - Success/failure of each step  
    - Store logs under `logs/` with a filename pattern `run-<ISO8601>.log`.  

11. **Component‑Level Re‑run**  
    - Provide a CLI flag `--component <source‑file‑path>` that limits the conversion to a single Spring Boot file, re‑using the previously generated inventory and project skeleton.  

12. **Documentation**  
    - Include a `README.md` that explains:  
      - Prerequisites (Java 17, Maven, Python 3.10+, API keys)  
      - Installation (`pip install -r requirements.txt`)  
      - How to run the tool (full conversion vs. component re‑run)  
      - How the AI options are selected and how to add new providers  
      - How to interpret the inventory, conversion, and run logs  
      - Evaluation metrics (build success %, functional parity, mapping accuracy, reviewer effort).  

## Technical Approach  

| Aspect | Choice |
|--------|--------|
| **Language** | Python 3.10+ (for orchestration, parsing, templating, subprocess handling). |
| **Java parsing** | `javalang` or `javaparser` via the `jpype` bridge; fallback to simple regex for limited scope. |
| **LLM integration** | `openai` SDK for OpenAI models, `anthropic` SDK for Claude models. Abstracted behind `ai_client.py`. |
| **Templating** | Jinja2 for Maven `pom.xml` and `mule-artifact.json`. |
| **Project generation** | Pure file I/O; no external code generators. |
| **Build execution** | `subprocess.run([...], cwd=project_dir, capture_output=True, text=True)`. |
| **Logging** | Python `logging` module with JSON‑line formatter for easy parsing. |
| **Packaging** | All source files live under `res/poc-and-documentation-spring-boot-to-mulesoft-code/`. |
| **Testing** | Minimal unit tests for the CLI wrapper (pytest). No need for full integration tests in the POC. |

## Files To Produce  

- `convert.py` – Main CLI entry point (`python convert.py <zip|git> [--component …]`).  
- `ai_client.py` – Wrapper for OpenAI & Anthropic calls, handles retries and cost accounting.  
- `inventory.py` – Parses Spring Boot source and emits `inventory-report.json`.  
- `templates/mapping_guide.txt` – Human‑written deterministic mapping guide used in every prompt.  
- `templates/pom.xml.j2` – Jinja2 template for the Mule Maven POM.  
- `templates/mule-artifact.json.j2` – Jinja2 template for `mule-artifact.json`.  
- `README.md` – User‑facing documentation (installation, usage, evaluation).  
- `requirements.txt` – Python dependencies (`openai`, `anthropic`, `jinja2`, `pyyaml`, `requests`, `pytest`).  
- `sample/` – Two small Spring Boot example services covering all required constructs (can be used for manual testing).  
- `logs/` – Directory created at runtime; contains `run-<timestamp>.log`.  
- `output/` – Directory created at runtime; contains the generated Mule project, `inventory-report.json`, `conversion-report.json`, `api-spec.yaml`, and MUnit suites.  

## Acceptance Criteria  

- [ ] The CLI accepts a zip file **or** a Git HTTPS URL and validates the Spring Boot project compiles.  
- [ ] `inventory-report.json` lists every required construct from the source code.  
- [ ] All secrets in `application*.yml` are replaced with `{{SECRET}}` before any LLM request.  
- [ ] For each source file, a prompt containing the mapping guide is sent to **both** OpenAI and Anthropic models; the response is written to the correct Mule artefact location.  
- [ ] Generated Mule project contains `pom.xml`, `mule-artifact.json`, proper directory layout, API spec (`api-spec.yaml`), and MUnit test suites.  
- [ ] `mvn -B clean verify` runs successfully **or** the tool performs up to 3 automated retry attempts per failing component.  
- [ ] `conversion-report.json` includes a record for **every** source construct, with confidence level and any TODO comments.  
- [ ] `run.log` records model name, version, token usage, cost estimate, timestamps, and step outcomes.  
- [ ] The `--component` flag limits conversion to a single source file without regenerating the whole project.  
- [ ] `README.md` provides clear, step‑by‑step instructions and explains how to interpret the generated artefacts and metrics.  
- [ ] The POC can be executed on a fresh machine with only the listed prerequisites installed.  

## Assumptions  

1. **Spring Boot version** – 3.x running on Java 17 (as stated in the raw requirements).  
2. **Mule runtime** – Mule 4 LTS (currently 4.5.x) with Java 17 compatibility.  
3. **AI access** – Valid API keys for OpenAI and Anthropic are available in environment variables `OPENAI_API_KEY` and `ANTHROPIC_API_KEY`.  
4. **Cost tracking** – Provider pricing is static (OpenAI $0.005 per 1 k tokens, Anthropic $0.003 per 1 k tokens) and used for estimation only.  
5. **Maven** – Maven 3.9+ is installed and reachable via the `mvn` command on the PATH.  
6. **Git** – If a Git URL is supplied, `git` is installed and the repository is publicly accessible or credentials are handled externally.  
7. **Mapping guide completeness** – The deterministic parts of the mapping (e.g., controller → APIkit) are fully covered in `templates/mapping_guide.txt`; any gaps are expected to be resolved by the LLM.  
8. **Security** – The organization’s policy permits sending non‑secret source code to the selected LLM providers; no client‑specific code will be used in the POC.  
9. **Retry limit** – A maximum of **3** AI‑driven fix attempts per component is sufficient to demonstrate the feedback loop.  
10. **Output size** – The generated Mule project fits comfortably within a typical Git repository (< 50 MB).  

---  

*Prepared by the Business Analyst / PM for RES‑3.*
