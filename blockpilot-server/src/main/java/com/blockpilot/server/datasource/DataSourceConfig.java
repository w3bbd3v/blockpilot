package com.blockpilot.server.datasource;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
class DataSourceConfig {

    private static final Duration REMOTE_TIMEOUT = Duration.ofSeconds(10);

    @Bean
    RestClient remoteValueRestClient() {
        return restClient(REMOTE_TIMEOUT);
    }

    /** Gives up when connecting, or waiting for the next part of the reply, takes longer than the timeout. */
    static RestClient restClient(Duration timeout) {
        return RestClient.builder()
            .requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient(Timeout.of(timeout))))
            .build();
    }

    private static CloseableHttpClient httpClient(Timeout timeout) {
        var connections = PoolingHttpClientConnectionManagerBuilder.create()
            .useSystemProperties()
            .setDefaultConnectionConfig(ConnectionConfig.custom().setConnectTimeout(timeout).build())
            .build();
        return HttpClients.custom()
            .useSystemProperties()
            .setConnectionManager(connections)
            .setDefaultRequestConfig(RequestConfig.custom().setResponseTimeout(timeout).build())
            .build();
    }
}
