package com.shiv.export_service.exporter;

import com.aspose.slides.*;
import com.shiv.reportplatform.common.dto.ReportRowDto;

import java.awt.*;

/**
 * Drawing helpers shared by the PPTX and PNG exporters.
 * Final class + private constructor = a pure utility class that cannot be instantiated.
 */
final class SlideHelper {

    private SlideHelper() {
    }

    /** Finds the empty layout. Falls back to the first layout if the template has none. */
    static ILayoutSlide blankLayout(Presentation pres){
        ILayoutSlide blank = pres.getLayoutSlides().getByType(SlideLayoutType.Blank);
        return blank != null ? blank : pres.getLayoutSlides().get_Item(0);
    }

    /** Adds a borderless, transparent, left-aligned text box. */
    static IAutoShape addText(ISlide slide , String text, float x, float y, float w, float h,
                              float fontSize, boolean bold){
        IAutoShape shape = slide.getShapes().addAutoShape(ShapeType.Rectangle,x,y,w,h);
        shape.getFillFormat().setFillType(FillType.NoFill);
        shape.getLineFormat().getFillFormat().setFillType(FillType.NoFill);

        ITextFrame frame = shape.getTextFrame();
        frame.setText(text);
        frame.getParagraphs().get_Item(0).getParagraphFormat().setAlignment(TextAlignment.Left);

        IPortionFormat format = frame.getParagraphs().get_Item(0).getPortions().get_Item(0).getPortionFormat();
        format.setFontHeight(fontSize);
        format.setFontBold(bold ? NullableBool.True : NullableBool.False);
        // Shapes default to white text, so we set a visible color explicitly
        format.getFillFormat().setFillType(FillType.Solid);
        format.getFillFormat().getSolidFillColor().setColor(Color.DARK_GRAY);
        return shape;
    }

    /** Adds a single-series column chart of the first maxPoints rows. */
    static void addColumnChart(ISlide slide, java.util.List<ReportRowDto> rows,
                              float x, float y, float w, float h, int maxPoints) {
        IChart chart = slide.getShapes().addChart(ChartType.ClusteredColumn, x, y, w, h);

        IChartData data = chart.getChartData();
        IChartDataWorkbook wb = data.getChartDataWorkbook();

        // A new chart ships with demo data. Remove it before adding ours.
        data.getSeries().clear();
        data.getCategories().clear();

        data.getSeries().add(wb.getCell(0, 0, 1, "Value"), chart.getType());
        IChartSeries series = data.getSeries().get_Item(0);

        java.util.List<ReportRowDto> points = rows.subList(0, Math.min(rows.size(),maxPoints));
        for (int i = 0; i < points.size(); i++) {
            ReportRowDto r = points.get(i);
            data.getCategories().add(wb.getCell(0, i + 1, 0, r.label()));
            series.getDataPoints().addDataPointForBarSeries(wb.getCell(0, i + 1, 1, r.value().doubleValue()));
        }

        chart.hasLegend();   // one series, so a legend would just be noise
    }
}
