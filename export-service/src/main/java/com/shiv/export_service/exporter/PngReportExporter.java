package com.shiv.export_service.exporter;

import com.aspose.slides.*;
import com.shiv.export_service.exception.ExportException;
import com.shiv.reportplatform.common.dto.ExportFormat;
import com.shiv.reportplatform.common.dto.ReportDto;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;

/**
 * Exports a report as a PNG image by building ONE summary slide
 * (title, description, chart) and rendering it with Aspose.Slides.
 */
@Component
public class PngReportExporter implements ReportExporter {

    private static final int MAX_CHART_POINTS = 12;
    private static final float MARGIN = 40f;
    private static final float CONTENT_WIDTH = 640f;   // slide is 720 x 405 points
    // Render scale: 2x gives 1440 x 810 pixels, sharp enough for retina screens and reports.
    // Memory grows with the square of this number, so don't raise it casually.
    private static final float RENDER_SCALE = 2f;

    @Override
    public ExportFormat supportedFormat() {
        return ExportFormat.PNG;
    }

    @Override
    public byte[] export(ReportDto report) {
        Presentation pres = new Presentation();   // native resources, must be disposed
        IImage image = null;                      // also native, also must be disposed
        try {
            pres.getSlideSize().setSize(SlideSizeType.OnScreen16x9, SlideSizeScaleType.EnsureFit);

            ILayoutSlide blank = SlideHelper.blankLayout(pres);
            ISlide slide = pres.getSlides().addEmptySlide(blank);
            pres.getSlides().removeAt(0);          // drop the default slide, ours is now index 0

            SlideHelper.addText(slide, report.title(), MARGIN, 15, CONTENT_WIDTH, 40, 26, true);
            if (report.description() != null && !report.description().isBlank()) {
                SlideHelper.addText(slide, report.description(), MARGIN, 55, CONTENT_WIDTH, 30, 14, false);
            }
            SlideHelper.addColumnChart(slide, report.rows(), MARGIN, 95, CONTENT_WIDTH, 295, MAX_CHART_POINTS);

            // Render the slide to a bitmap, then encode as PNG into memory
            image = slide.getImage(RENDER_SCALE, RENDER_SCALE);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            image.save(out, ImageFormat.Png);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ExportException("Failed to generate PNG for report " + report.id(), e);
        } finally {
            if(image != null){
                image.dispose();
            }
            pres.dispose();
        }
    }

}
