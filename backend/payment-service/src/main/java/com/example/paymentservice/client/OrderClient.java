package com.example.paymentservice.client;

import com.example.paymentservice.dto.OrderSummaryResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class OrderClient {

    private final RestClient restClient;

    public OrderClient(
            ObjectProvider<RestClient.Builder> builderProvider,
            @Value("${services.order.url}") String url
    ) {
        RestClient.Builder builder = builderProvider.getIfAvailable(RestClient::builder);
        this.restClient = builder.baseUrl(url).build();
    }

    public OrderSummaryResponse getById(Long orderId) {
        return restClient.get()
                .uri("/api/orders/{id}", orderId)
                .retrieve()
                .body(OrderSummaryResponse.class);
    }
}
