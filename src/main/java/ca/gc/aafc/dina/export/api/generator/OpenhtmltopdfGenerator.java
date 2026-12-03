package ca.gc.aafc.dina.export.api.generator;

import java.io.IOException;
import java.io.OutputStream;

import org.springframework.stereotype.Service;

import com.openhtmltopdf.outputdevice.helper.BaseRendererBuilder;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

@Service
public class OpenhtmltopdfGenerator implements PDFGenerator {

  public static final BaseRendererBuilder.PageSizeUnits DEFAULT_PAGE_UNIT = BaseRendererBuilder.PageSizeUnits.MM;
  //private static final float DEFAULT_PAGE_WIDTH = 210;
  //private static final float DEFAULT_PAGE_HEIGHT = 297;

  private static final float DEFAULT_PAGE_WIDTH = 42;
  private static final float DEFAULT_PAGE_HEIGHT = 60;

  @Override
  public void generatePDF(String html, String baseDocumentUri, OutputStream os) throws IOException {

    PdfRendererBuilder builder = new PdfRendererBuilder();
    builder.withHtmlContent(html, baseDocumentUri);

    // Templates can override this fallback with an @page size declaration.
    builder.useDefaultPageSize(DEFAULT_PAGE_WIDTH, DEFAULT_PAGE_HEIGHT, DEFAULT_PAGE_UNIT);
    builder.toStream(os);
    builder.run();
  }
}
