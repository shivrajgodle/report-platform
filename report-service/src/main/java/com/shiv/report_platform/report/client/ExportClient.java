package com.shiv.report_platform.report.client;

import com.shiv.report_platform.exception.ExportFailedException;
import com.shiv.report_platform.exception.ExportUnavailableException;
import com.shiv.reportplatform.common.dto.ExportFormat;
import com.shiv.reportplatform.common.dto.ExportRequest;
import com.shiv.reportplatform.common.dto.ReportDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;


/**
 * The ONLY class that knows how to talk to export-service.
 * If the protocol changes (gRPC, a message queue), only this class changes.
 */
@Component
public class ExportClient {

    private static final Logger log = LoggerFactory.getLogger(ExportClient.class);

    private final RestClient restClient;

    // Bean name matches the method name in RestClientConfig ("exportRestClient")
    public ExportClient(RestClient exportRestClient) {
        this.restClient = exportRestClient;
    }

    public byte[] export(ReportDto report, ExportFormat format){
        try{
            byte[] file = restClient.post()
                    .uri("/api/v1/exports")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(new ExportRequest(report,format))
                    .retrieve()
                    .body(byte[].class);

            if(file == null || file.length == 0){
                throw new ExportFailedException("export-service returned an empty file", null);
            }
            return file;
        } catch (ResourceAccessException e) {
            // Connection refused, DNS failure, connect or read timeout
            log.error("export-service unreachable: {}", e.getMessage());
            throw new ExportUnavailableException("export-service unreachable", e);
        } catch(RestClientResponseException e){
            log.error("export-service returned status={} body={}",e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new ExportFailedException("export-service returned "+ e.getStatusCode().value(),e);
        }
    }
}
