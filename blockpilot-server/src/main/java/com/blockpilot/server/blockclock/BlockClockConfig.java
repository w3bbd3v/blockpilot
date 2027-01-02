package com.blockpilot.server.blockclock;

import com.blockpilot.server.http.OutboundHttp;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.convert.DurationUnit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.time.temporal.ChronoUnit;

@Configuration
class BlockClockConfig {

    @Bean
    CloseableHttpClient blockClockHttpClient(
            @Value("${blockclock.password:}") String password,
            @Value("${blockclock.connect-timeout}") @DurationUnit(ChronoUnit.SECONDS) Duration connectTimeout,
            @Value("${blockclock.response-timeout}") @DurationUnit(ChronoUnit.SECONDS) Duration responseTimeout) {
        var builder = OutboundHttp.clientBuilder(connectTimeout, responseTimeout).disableAutomaticRetries();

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
