package ua.com.reactive.gr_403_reactive.router;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.server.*;
import ua.com.reactive.gr_403_reactive.handler.CoffeeHandler;

@Configuration(proxyBeanMethods = false)
public class CoffeeRouter {

    @Bean
    public RouterFunction<ServerResponse> route(CoffeeHandler h) {
        return RouterFunctions
                .route(RequestPredicates.GET("/").and(RequestPredicates.accept(MediaType.TEXT_HTML)), h::home)
                .andRoute(RequestPredicates.GET("/index"), h::index)
                .andRoute(RequestPredicates.GET("/drinks"), h::listDrinks)
                .andRoute(RequestPredicates.GET("/users"), h::listUsers)
                .andRoute(RequestPredicates.GET("/ingredients"), h::getIngredientStock)
                .andRoute(RequestPredicates.POST("/purchase").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), h::purchase)
                .andRoute(RequestPredicates.POST("/admin/refill").and(RequestPredicates.accept(MediaType.APPLICATION_JSON)), h::adminRefill);
    }
}
