package cz.fi.muni.pa165.game.integration;


import am.ik.spring.http.client.RetryableClientHttpRequestInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.util.backoff.FixedBackOff;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;



@Component
@Slf4j
public class TeamServiceClient {

    @Value("${team-service.base-url}")
    private String baseUrl;

    @Value("${team-service.retry.wait-time}")
    private int waitTime;

    @Value("${team-service.retry.max-attempts}")
    private int retryCount;

    @Bean
    public TeamService teamService() {
        RestClient client = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Content-Type", "application/json")
                .requestInterceptor(new RetryableClientHttpRequestInterceptor(
                        new FixedBackOff(waitTime, retryCount))).build();
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(RestClientAdapter.create(client)).build();
        return factory.createClient(TeamService.class);
    }
}
