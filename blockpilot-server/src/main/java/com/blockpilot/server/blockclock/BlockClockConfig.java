package com.blockpilot.server.blockclock;

import com.blockpilot.server.http.OutboundHttp;
import org.apache.hc.client5.http.auth.AuthScope;
import org.apache.hc.client5.http.auth.UsernamePasswordCredentials;
import org.apache.hc.client5.http.impl.auth.BasicCredentialsProvider;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
class BlockClockConfig {

    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(5);
    /** Generous, because a command that times out may still have changed the display. */
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(30);

    @Bean
    CloseableHttpClient blockClockHttpClient(@Value("${blockclock.password:}") String password) {
        return httpClient(password, RESPONSE_TIMEOUT);
    }

    static CloseableHttpClient httpClient(String password, Duration responseTimeout) {
        var builder = OutboundHttp.clientBuilder(CONNECT_TIMEOUT, responseTimeout).disableAutomaticRetries();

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
