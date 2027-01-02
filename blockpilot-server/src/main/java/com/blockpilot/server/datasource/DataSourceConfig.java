package com.blockpilot.server.datasource;

import com.blockpilot.server.http.OutboundHttp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Configuration
class DataSourceConfig {

    @Bean
    RestClient remoteValueRestClient(@Value("${data-sources.timeout}") @DurationUnit(ChronoUnit.SECONDS) Duration timeout) {
        return OutboundHttp.restClient(timeout);
    }
}
