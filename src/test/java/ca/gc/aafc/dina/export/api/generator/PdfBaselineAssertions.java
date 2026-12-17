package ca.gc.aafc.dina.export.api.generator;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/**
 * Compares generated PDFs to committed baselines pixel by pixel so that changes to the
 * PDF generation library (e.g. openhtmltopdf upgrades) that alter the rendered output are detected.
 * Both PDFs are rasterized by the same PDFBox version, so only differences in the PDF content are reported.
 * Run with -Dpdf.baseline.update=true to overwrite the baselines when a change is intended.
 */
public final class PdfBaselineAssertions {

  public static final Path BASELINE_DIR = Path.of("src", "test", "resources", "pdf-baselines");
  private static final Path DIFF_DIR = Path.of("target", "pdf-baseline-diff");
  private static final String UPDATE_PROPERTY = "pdf.baseline.update";
  private static final float RENDER_DPI = 300;
  private static final int DIFF_COLOR = 0xFF0000;

  private PdfBaselineAssertions() {
  }

  public static void assertMatchesBaseline(String baselineFileName, byte[] actualPdf) throws IOException {
    Path baselinePath = BASELINE_DIR.resolve(baselineFileName);

    if (Boolean.getBoolean(UPDATE_PROPERTY)) {
      Files.createDirectories(BASELINE_DIR);
      Files.write(baselinePath, actualPdf);
      return;
    }

    assertTrue(Files.exists(baselinePath), "Missing PDF baseline " + baselinePath
      + ". Run with -D" + UPDATE_PROPERTY + "=true to create it.");

    try (PDDocument expected = Loader.loadPDF(Files.readAllBytes(baselinePath));
         PDDocument actual = Loader.loadPDF(actualPdf)) {
      assertEquals(expected.getNumberOfPages(), actual.getNumberOfPages(),
        "Page count differs from baseline " + baselineFileName);

      PDFRenderer expectedRenderer = new PDFRenderer(expected);
      PDFRenderer actualRenderer = new PDFRenderer(actual);
      for (int page = 0; page < expected.getNumberOfPages(); page++) {
        PDRectangle expectedBox = expected.getPage(page).getMediaBox();
        PDRectangle actualBox = actual.getPage(page).getMediaBox();
        assertEquals(expectedBox.getWidth(), actualBox.getWidth(), 0.01,
          "Page " + (page + 1) + " width differs from baseline " + baselineFileName);
        assertEquals(expectedBox.getHeight(), actualBox.getHeight(), 0.01,
          "Page " + (page + 1) + " height differs from baseline " + baselineFileName);

        BufferedImage expectedImage = expectedRenderer.renderImageWithDPI(page, RENDER_DPI, ImageType.RGB);
        BufferedImage actualImage = actualRenderer.renderImageWithDPI(page, RENDER_DPI, ImageType.RGB);
        comparePage(baselineFileName, page + 1, expectedImage, actualImage);
      }
    }
  }

  private static void comparePage(String baselineFileName, int pageNumber, BufferedImage expected,
                                  BufferedImage actual) throws IOException {
    assertEquals(expected.getWidth(), actual.getWidth(), "Rendered width differs on page " + pageNumber);
    assertEquals(expected.getHeight(), actual.getHeight(), "Rendered height differs on page " + pageNumber);

    BufferedImage diff = new BufferedImage(expected.getWidth(), expected.getHeight(), BufferedImage.TYPE_INT_RGB);
    long differentPixels = 0;
    for (int y = 0; y < expected.getHeight(); y++) {
      for (int x = 0; x < expected.getWidth(); x++) {
        int expectedRgb = expected.getRGB(x, y);
        if (expectedRgb != actual.getRGB(x, y)) {
          differentPixels++;
          diff.setRGB(x, y, DIFF_COLOR);
        } else {
          // faded copy of the unchanged content to give context around the differences
          diff.setRGB(x, y, fade(expectedRgb));
        }
      }
    }

    if (differentPixels > 0) {
      String prefix = baselineFileName.replaceFirst("\\.pdf$", "") + "-page" + pageNumber;
      Files.createDirectories(DIFF_DIR);
      ImageIO.write(expected, "png", DIFF_DIR.resolve(prefix + "-expected.png").toFile());
      ImageIO.write(actual, "png", DIFF_DIR.resolve(prefix + "-actual.png").toFile());
      ImageIO.write(diff, "png", DIFF_DIR.resolve(prefix + "-diff.png").toFile());
      fail(differentPixels + " pixel(s) differ from baseline " + baselineFileName + " on page " + pageNumber
        + ". See " + DIFF_DIR.toAbsolutePath() + ". If the change is intended, run with -D"
        + UPDATE_PROPERTY + "=true to update the baseline.");
    }
  }

  private static int fade(int rgb) {
    int r = 255 - (255 - ((rgb >> 16) & 0xFF)) / 4;
    int g = 255 - (255 - ((rgb >> 8) & 0xFF)) / 4;
    int b = 255 - (255 - (rgb & 0xFF)) / 4;
    return (r << 16) | (g << 8) | b;
  }
}
