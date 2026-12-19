package com.example.paymentservice.client;

import com.example.paymentservice.dto.CustomerSummaryResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CustomerClient {

    private final RestClient restClient;

    public CustomerClient(
            ObjectProvider<RestClient.Builder> builderProvider,
            @Value("${services.customer.url}") String url
    ) {
        RestClient.Builder builder = builderProvider.getIfAvailable(RestClient::builder);
        this.restClient = builder.baseUrl(url).build();
    }

    public CustomerSummaryResponse getById(Long customerId) {
        return restClient.get()
                .uri("/api/customers/{id}", customerId)
                .retrieve()
                .body(CustomerSummaryResponse.class);
    }
}
