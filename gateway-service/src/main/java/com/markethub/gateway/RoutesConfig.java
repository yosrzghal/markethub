package com.markethub.gateway;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Point d'entrée unique (port 8080). Aucune logique métier, aucune donnée : la gateway ne fait
 * que router.
 *
 *   /api/vendors/**, /api/products/**       -> catalog-service
 *   /api/orders/**                          -> order-service
 *   /api/stocks/**, /api/reservations/**    -> inventory-service
 *   /api/commissions/**, /api/payouts/**    -> payout-service
 *   /docs/{catalog|order|inventory|payout}  -> description OpenAPI de chaque service
 */
@Configuration
public class RoutesConfig {
    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder,
                               @Value("${markethub.routes.catalog}") String catalog,
                               @Value("${markethub.routes.order}") String order,
                               @Value("${markethub.routes.inventory}") String inventory,
                               @Value("${markethub.routes.payout}") String payout) {
        return builder.routes()
                // API
                .route("catalog", r -> r.path("/api/vendors/**", "/api/products/**").uri(catalog))
                .route("orders", r -> r.path("/api/orders/**").uri(order))
                .route("inventory", r -> r.path("/api/stocks/**", "/api/reservations/**").uri(inventory))
                .route("payouts", r -> r.path("/api/commissions/**", "/api/payouts/**").uri(payout))
                // Documentation Swagger
                .route("catalog-docs", r -> r.path("/docs/catalog")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri(catalog))
                .route("orders-docs", r -> r.path("/docs/order")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri(order))
                .route("inventory-docs", r -> r.path("/docs/inventory")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri(inventory))
                .route("payouts-docs", r -> r.path("/docs/payout")
                        .filters(f -> f.setPath("/v3/api-docs"))
                        .uri(payout))
                .build();
    }
}