package net.javaguides.apigateway;

import org.springframework.cloud.gateway.server.mvc.filter.LoadBalancerFilterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.function.RequestPredicates;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;

@Configuration
public class GatewayConfig {

    @Bean
    public RouterFunction<ServerResponse> accountServiceRoute() {
        return GatewayRouterFunctions.route("account-service")
                .route(RequestPredicates.path("/api/accounts/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("account-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> transferServiceRoute() {
        return GatewayRouterFunctions.route("transfer-service")
                .route(RequestPredicates.path("/api/transfers/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("transfer-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> fraudServiceRoute() {
        return GatewayRouterFunctions.route("fraud-service")
                .route(RequestPredicates.path("/api/fraud-checks/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("fraud-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> ledgerServiceRoute() {
        return GatewayRouterFunctions.route("ledger-service")
                .route(RequestPredicates.path("/api/ledger-entries/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("ledger-service"))
                .build();
    }

    @Bean
    public RouterFunction<ServerResponse> notificationServiceRoute() {
        return GatewayRouterFunctions.route("notification-service")
                .route(RequestPredicates.path("/api/notifications/**"), HandlerFunctions.http())
                .filter(LoadBalancerFilterFunctions.lb("notification-service"))
                .build();
    }
}
