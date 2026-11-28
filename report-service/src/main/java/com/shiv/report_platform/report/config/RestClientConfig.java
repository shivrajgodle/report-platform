package com.shiv.report_platform.report.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    /**
     * RestClient pointing at export-service.
     * TIMEOUTS ARE MANDATORY in production: without them, one hung downstream
     * service blocks your request threads forever and takes this service down too.
     */
    @Bean
    public RestClient exportRestClient(ExportClientProperties props) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(props.connectTimeout());
        factory.setReadTimeout(props.readTimeout());

        return RestClient.builder().baseUrl(props.baseUrl()).requestFactory(factory).build();
    }

}
