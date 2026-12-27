package com.blockpilot.server.datasource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
class DataSourceConfig {

    @Bean
    RestClient remoteValueRestClient() {
        return RestClient.create();
    }
}
