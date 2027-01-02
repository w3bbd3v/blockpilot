package com.blockpilot.server.http;

import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.core5.util.Timeout;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

/** HTTP clients that give up instead of waiting forever, which is what they do unless told otherwise. */
public final class OutboundHttp {

    private static final Duration INTERNET_TIMEOUT = Duration.ofSeconds(10);

    private OutboundHttp() {}

    /** For sites on the internet. */
    public static RestClient restClient() {
        return restClient(INTERNET_TIMEOUT);
    }

    public static RestClient restClient(Duration timeout) {
        var httpClient = clientBuilder(timeout, timeout).useSystemProperties().build();
        return RestClient.builder()
            .requestFactory(new HttpComponentsClientHttpRequestFactory(httpClient))
            .build();
    }

    /** The response timeout is for each wait for more of the reply, so a slow but steady reply still arrives. */
    public static HttpClientBuilder clientBuilder(Duration connectTimeout, Duration responseTimeout) {
        var connections = PoolingHttpClientConnectionManagerBuilder.create()
            .useSystemProperties()
            .setDefaultConnectionConfig(
                ConnectionConfig.custom().setConnectTimeout(Timeout.of(connectTimeout)).build())
            .build();
        return HttpClients.custom()
            .setConnectionManager(connections)
            .setDefaultRequestConfig(
                RequestConfig.custom().setResponseTimeout(Timeout.of(responseTimeout)).build());
    }
}
