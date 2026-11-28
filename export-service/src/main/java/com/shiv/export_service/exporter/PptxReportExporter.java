package com.shiv.export_service.exporter;

import com.aspose.slides.*;
import com.shiv.export_service.exception.ExportException;
import com.shiv.reportplatform.common.dto.ExportFormat;
import com.shiv.reportplatform.common.dto.ReportDto;
import com.shiv.reportplatform.common.dto.ReportRowDto;
import org.springframework.stereotype.Component;

import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.io.ByteArrayOutputStream;
import java.util.Locale;

/**
 * Exports a report to PowerPoint (.pptx) using Aspose.Slides.
 *
 * Deck structure:
 *   1. Title slide (title + description)
 *   2..N. Table slides (max ROWS_PER_SLIDE rows each, so long reports never overflow)
 *   Last. Column chart of the first MAX_CHART_POINTS rows
 *
 * All coordinates are in points on a 16:9 slide (720 x 405).
 * Note: Aspose.Slides collections use get_Item(index), not get(index).
 */
@Component
public class PptxReportExporter implements ReportExporter {

    private static final int ROWS_PER_SLIDE = 9;
    private static final int MAX_CHART_POINTS = 12;
    private static final float MARGIN = 40f;
    private static final float CONTENT_WIDTH = 640f;

    @Override
    public ExportFormat supportedFormat() {
        return ExportFormat.PPTX;
    }

    @Override
    public byte[] export(ReportDto report) {
        Presentation pres = new Presentation();   // native resources: dispose() is mandatory
        try {
            pres.getSlideSize().setSize(SlideSizeType.OnScreen16x9, SlideSizeScaleType.EnsureFit);

            ILayoutSlide blank = SlideHelper.blankLayout(pres);

            addTitleSlide(pres, blank, report);
            addTableSlides(pres, blank, report);
            addChartSlide(pres, blank, report);

            pres.getSlides().removeAt(0);   // drop the default slide a new Presentation starts with

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            pres.save(out, SaveFormat.Pptx);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ExportException("Failed to generate PPTX for report " + report.id(), e);
        } finally {
            pres.dispose();
        }
    }

    private void addTitleSlide(Presentation pres, ILayoutSlide layout, ReportDto report) {
        ISlide slide = pres.getSlides().addEmptySlide(layout);
        SlideHelper.addText(slide, report.title(), MARGIN, 120, CONTENT_WIDTH, 80, 36, true);
        if (report.description() != null && !report.description().isBlank()) {
            SlideHelper.addText(slide, report.description(), MARGIN, 205, CONTENT_WIDTH, 60, 18, false);
        }
    }

    private void addTableSlides(Presentation pres, ILayoutSlide layout, ReportDto report) {
        List<ReportRowDto> rows = report.rows();
        int pages = (int) Math.ceil(rows.size() / (double) ROWS_PER_SLIDE);

        for (int page = 0; page < pages; page++) {
            ISlide slide = pres.getSlides().addEmptySlide(layout);
            SlideHelper.addText(slide, "Data (" + (page + 1) + "/" + pages + ")",
                    MARGIN, 20, CONTENT_WIDTH, 40, 24, true);

            List<ReportRowDto> chunk = rows.subList(
                    page * ROWS_PER_SLIDE, Math.min(rows.size(), (page + 1) * ROWS_PER_SLIDE));

            double[] colWidths = {300, 160, 180};
            double[] rowHeights = new double[chunk.size() + 1];   // +1 for the header row
            Arrays.fill(rowHeights, 28);

            ITable table = slide.getShapes().addTable(MARGIN, 70, colWidths, rowHeights);

            PortionFormat tableText = new PortionFormat();
            tableText.setFontHeight(12);
            table.setTextFormat(tableText);

            // table.get_Item(column, row): the column comes first
            setCell(table, 0, 0, "Label");
            setCell(table, 1, 0, "Value");
            setCell(table, 2, 0, "Category");

            for (int i = 0; i < chunk.size(); i++) {
                ReportRowDto r = chunk.get(i);
                setCell(table, 0, i + 1, r.label());
                setCell(table, 1, i + 1, String.format(Locale.US, "%,.2f", r.value()));
                setCell(table, 2, i + 1, r.category() == null ? "" : r.category());
            }
        }
    }

    private void addChartSlide(Presentation pres, ILayoutSlide layout, ReportDto report) {
        ISlide slide = pres.getSlides().addEmptySlide(layout);
        SlideHelper.addText(slide, "Overview", MARGIN, 20, CONTENT_WIDTH, 40, 24, true);
        SlideHelper.addColumnChart(slide, report.rows(), MARGIN, 70, CONTENT_WIDTH, 310, MAX_CHART_POINTS);
    }

    private void setCell(ITable table, int col, int row, String text) {
        table.get_Item(col, row).getTextFrame().setText(text);
    }
}