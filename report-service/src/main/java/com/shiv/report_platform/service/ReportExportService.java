package com.shiv.report_platform.service;

import com.shiv.report_platform.report.client.ExportClient;
import com.shiv.reportplatform.common.dto.ExportFormat;
import com.shiv.reportplatform.common.dto.ReportDto;
import org.springframework.stereotype.Service;

/** Orchestrates: load report from MongoDB, then ask export-service for the file. */
@Service
public class ReportExportService {

    /** Result bundle: the bytes plus the filename the controller should use. */
    public record ExportedFile(byte[] content, String filename, ExportFormat format) {
    }

    private final ReportService reportService;
    private final ExportClient exportClient;

    public ReportExportService(ReportService reportService, ExportClient exportClient) {
        this.reportService = reportService;
        this.exportClient = exportClient;
    }

    public ExportedFile export(String reportId, ExportFormat format) {
        ReportDto report = reportService.getById(reportId); // throws 404 if missing
        byte[] content = exportClient.export(report,format);

        // Keep only safe characters so the title can't break the response header
        String safeName = report.title().replaceAll("[^a-zA-Z0-9-_]", "_");
        return new ExportedFile(content, safeName + "." +format.getExtension(),format);
    }

}
