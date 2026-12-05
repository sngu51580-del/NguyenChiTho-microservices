package com.example.orderservice.client;

import com.example.orderservice.dto.MenuItemResponse;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/**
 * Giao tiếp đồng bộ với Menu Service bằng RestClient.
 * Địa chỉ Menu Service được cấu hình trong application.properties (services.menu.url).
 */
@Component
public class MenuClient {

    private final RestClient restClient;

    public MenuClient(
            ObjectProvider<RestClient.Builder> builderProvider,
            @Value("${services.menu.url}") String url
    ) {
        // Dùng RestClient.Builder do Spring Boot cung cấp; nếu không có thì tự tạo
        RestClient.Builder builder = builderProvider.getIfAvailable(RestClient::builder);
        this.restClient = builder
                .baseUrl(url)
                .build();
    }

    public MenuItemResponse getById(Long id) {
        return restClient.get()
                .uri("/api/menu-items/{id}", id)
                .retrieve()
                .body(MenuItemResponse.class);
    }
}
