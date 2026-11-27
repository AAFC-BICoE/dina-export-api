# Project guidance

## Project structure

- This is a Java 25 Spring Boot API built with Maven.
- Application code is under `src/main/java/ca/gc/aafc/dina/export/api`.
- Application configuration, database changelogs, templates, and schemas are under `src/main/resources`.
- Tests and test fixtures are under `src/test/java` and `src/test/resources`.
- API and configuration documentation is in `docs/`.
- Do not edit generated build output under `target/`.

## Development

- Follow the existing package structure and nearby implementation and test patterns.
- Keep database schema changes in Liquibase changelog files under `src/main/resources/db/changelog`.
- Keep report and label template changes in the corresponding resources under `src/main/resources/templates`.
- Add or update focused tests for behavior changes. Unit tests use `*Test`; integration tests commonly use `*IT`.
- Integration tests extending `BaseIntegrationTest` use the shared Spring test configuration and PostgreSQL Testcontainers initializer.

## Report and label generation

- Report templates are database records that identify a Freemarker template, its intermediate media type, final media type, and whether barcodes are needed. Label templates use the same report-request pipeline as other reports.
- A `report-request` supplies a `reportTemplateUUID` and a `payload`. The payload is passed to the template as Freemarker data; label templates generally iterate `elements` and read each element's `data.attributes`.
- `ReportRequestService` creates a UUID-named working directory under the generated reports/labels folder. If `includesBarcode` is enabled, it reads `elements[*].barcode` (`id` and `content`) and writes `<id>.png` before rendering the template.
- The default barcode configuration is a 600×600 square Data Matrix. Templates that display these images should use the barcode `id` in the image filename, such as `<img src="${element.barcode.id}.png">`.
- The template is rendered to an intermediate file. HTML-to-PDF uses OpenHTMLtoPDF and the working directory as the base URI, allowing generated images to resolve by relative path. The PDF generator's 42×60 mm page size is a fallback; set `size: <width> <height>` in the template's CSS `@page` rule to choose stock-specific dimensions without changing Java code. Intermediate HTML is removed after PDF generation.
- The culture vial-top template flows labels vertically on each page and keeps each label together during pagination. At its current 42×60 mm page size and 10.5 mm label height, it fits five labels per page; update layout and pagination tests if stock dimensions or label spacing change.
- The generated file is downloaded from `GET /api/v1/file/{uuid}`; the default download type is `LABEL`. Keep report/label generation and download behavior consistent when changing filenames or output formats.
- Freemarker's configured loader is `classpath:/templates/`, while `ReportTemplateFileService` downloads templates to the configured template folder. Check how a template is made visible to Freemarker before assuming downloaded templates are available at render time.
- `FreemarkerReportGeneratorIT` covers the culture vial-top label template and generates a PDF preview under `target/`; use it when changing that template's content or layout.

## Validation

Run the relevant checks before submitting changes. CI runs:

```sh
mvn -B -q verify
mvn -q checkstyle:check
mvn -q spotbugs:check
```

`verify` runs the Maven test and integration-test lifecycle as well as packaging and configured verification tasks. For a small change, you may first run the applicable targeted tests, then run the checks above when practical.
