package com.blockpilot.server.blockclock;

import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class BlockClockConfig {

    @Bean
    CloseableHttpClient blockClockHttpClient(@Value("${blockclock.password:}") String password) {
        var builder = HttpClients.custom().disableAutomaticRetries();

        if (!password.isEmpty()) {
            var credentials = new BasicCredentialsProvider();
            credentials.setCredentials(
                new AuthScope(null, -1),
                new UsernamePasswordCredentials("", password.toCharArray())
            );
            builder.setDefaultCredentialsProvider(credentials);
        }

        return builder.build();
    }
}
