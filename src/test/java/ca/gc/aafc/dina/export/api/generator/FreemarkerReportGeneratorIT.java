package ca.gc.aafc.dina.export.api.generator;

import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import ca.gc.aafc.dina.export.api.BaseIntegrationTest;
import ca.gc.aafc.dina.export.api.DinaExportModuleApiLauncher;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;
import jakarta.inject.Inject;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@SpringBootTest(classes = {BaseIntegrationTest.TestConfig.class, DinaExportModuleApiLauncher.class })
public class FreemarkerReportGeneratorIT extends BaseIntegrationTest {

  @Inject
  private FreemarkerReportGenerator freemarkerReportGenerator;

  @Inject
  private OpenhtmltopdfGenerator pdfGenerator;

  @Test
  public void testPdfPageSizeCanBeConfiguredByTemplateCss() throws IOException {
    String html = """
      <html><head><style>@page { size: 80mm 30mm; margin: 0; }</style></head>
      <body><div>Label</div></body></html>
      """;
    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    pdfGenerator.generatePDF(html, Path.of("target").toAbsolutePath().toUri().toString(), outputStream);

    try (PDDocument pdf = PDDocument.load(outputStream.toByteArray())) {
      assertEquals(80 * 72 / 25.4, pdf.getPage(0).getMediaBox().getWidth(), 0.1);
      assertEquals(30 * 72 / 25.4, pdf.getPage(0).getMediaBox().getHeight(), 0.1);
    }
  }

  @Test
  public void testCultureLabelsArePackedAcrossPages() throws IOException {
    List<Map<String, Object>> elements = IntStream.rangeClosed(1, 7)
      .mapToObj(index -> Map.<String, Object>of(
        "data", Map.of("attributes", Map.of(
          "effectiveScientificName", "Fusarium poae",
          "materialSampleName", "CHEM" + index + "A",
          "preparationDate", "2022-11-04",
          "materialSampleType", "CULTURE_STRAIN"))))
      .toList();

    Writer writer = new StringWriter();
    freemarkerReportGenerator.generateReport("labels/vial-top-label.ftlh",
      Map.of("elements", elements), writer);

    ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
    pdfGenerator.generatePDF(writer.toString(),
      Path.of("target").toAbsolutePath().toUri().toString(), outputStream);

    try (PDDocument pdf = PDDocument.load(outputStream.toByteArray())) {
      assertEquals(2, pdf.getNumberOfPages());

      PDFTextStripper textStripper = new PDFTextStripper();
      textStripper.setStartPage(1);
      textStripper.setEndPage(1);
      String firstPage = textStripper.getText(pdf);
      for (int index = 1; index <= 5; index++) {
        assertTrue(firstPage.contains("CHEM" + index + "A"));
      }
      assertFalse(firstPage.contains("CHEM6A"));

      textStripper.setStartPage(2);
      textStripper.setEndPage(2);
      String secondPage = textStripper.getText(pdf);
      assertTrue(secondPage.contains("CHEM6A"));
      assertTrue(secondPage.contains("CHEM7A"));
    }
  }

  @Test
  public void testCsvGeneration() throws IOException {
    Writer writer = new StringWriter();
    freemarkerReportGenerator.generateReport("testCsv.flt",
            Map.of("headers", List.of("h1", "h2", "h3"), "data", List.of(List.of("1", "2", "3"),List.of("11", "22", "33"))),
            writer);
    assertEquals("h1,h2,h31,2,311,22,33", StringUtils.deleteWhitespace(writer.toString()));
  }

  @Test
  public void testJsonGeneration() throws IOException {
    Writer writer = new StringWriter();
    freemarkerReportGenerator.generateReport("testJson.flt",
      Map.of("data", List.of(
        MyObject.builder()
          .sampleName("ABC-1")
          .extractName("b8")
          .date("2003-04-02").build(),
        MyObject.builder()
          .sampleName("ABC-2")
          .extractName("b45")
          .date("2003-04-03").build()
        )),
      writer);
    assertEquals("{\"payload\":[{\"lineId\":1,\"generatedName\":\"ABC-1_b8_2003-04-02\"},{\"lineId\":2,\"generatedName\":\"ABC-2_b45_2003-04-03\"}]}",
      StringUtils.deleteWhitespace(writer.toString()));
  }

  @Test
  public void testCultureLabelGeneration() throws IOException {
    Writer writer = new StringWriter();
    freemarkerReportGenerator.generateReport("labels/vial-top-label.ftlh",
      Map.of("elements", List.of(Map.of("data", Map.of("attributes", Map.of(
        "effectiveScientificName", "Fusarium poae",
        "materialSampleName", "CHEM1234B",
        "preparationDate", "2022-11-04",
        "materialSampleType", "CULTURE_STRAIN"
      ))))),
      writer);

    String output = writer.toString();
    assertTrue(output.contains("Fusarium poae"));
    assertTrue(output.contains("CHEM1234B"));
    assertTrue(output.contains("2022-11-04"));
    assertTrue(output.contains(">C<br />U<br />L<br />T<br />U<br />R<br />E</div>"));
    assertTrue(output.contains("<div>CHEM</div>"));
    assertTrue(output.contains("<div>1234</div>"));
    assertTrue(output.contains("<div>B</div>"));

    Path pdfPath = Path.of("target", "culture-label-preview.pdf");
    Files.createDirectories(pdfPath.getParent());
    try (OutputStream outputStream = Files.newOutputStream(pdfPath)) {
      pdfGenerator.generatePDF(output,
        Path.of("target").toAbsolutePath().toUri().toString(),
        outputStream);
    }
    assertTrue(Files.size(pdfPath) > 0);
  }

  @Test
  public void testUnsafeTemplate() {
    Writer writer = new StringWriter();
    IOException tEx = assertThrows(IOException.class,
      () -> freemarkerReportGenerator.generateReport("unsafe_demo.ftlh",
      Map.of(), writer));
    assertTrue(tEx.getMessage().contains("not allowed in the template for security reasons"));
  }

  @Setter
  @Getter
  @Builder
  public static class MyObject {
    private String sampleName;
    private String extractName;
    private String date;
  }

}
