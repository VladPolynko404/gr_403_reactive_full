package ua.com.reactive.gr_403_reactive.handler;

import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import ua.com.reactive.gr_403_reactive.entity.*;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Component
public class CoffeeHandler {

    // In-memory stores
    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<String, Drink> drinks = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> ingredientStock = new ConcurrentHashMap<>();

    public CoffeeHandler() {
        // seed demo users
        users.put(1L, new User(1L, "Alice", 10.0));
        users.put(2L, new User(2L, "Bob", 5.0));

        // seed ingredients
        ingredientStock.put("coffee", new AtomicInteger(50));
        ingredientStock.put("milk", new AtomicInteger(30));
        ingredientStock.put("water", new AtomicInteger(100));
        ingredientStock.put("chocolate", new AtomicInteger(10));

        // seed drinks
        drinks.put("espresso", new Drink("espresso", "Espresso", 2.0, 10,
                Map.of("coffee", 1, "water", 1)));
        drinks.put("latte", new Drink("latte", "Latte", 3.5, 5,
                Map.of("coffee", 1, "milk", 2, "water", 1)));
        drinks.put("mocha", new Drink("mocha", "Mocha", 4.0, 3,
                Map.of("coffee",1, "milk",1, "chocolate",1, "water",1)));
    }

    public Mono<ServerResponse> home(ServerRequest request) {
        return ServerResponse.temporaryRedirect(URI.create("/index")).build();
    }

    public Mono<ServerResponse> index(ServerRequest request) {
        Map<String, Object> model = new HashMap<>();
        model.put("drinks", drinks.values());
        model.put("users", users.values());
        return ServerResponse.ok().contentType(MediaType.TEXT_HTML).render("index", model);
    }

    public Mono<ServerResponse> listDrinks(ServerRequest request) {
        Flux<Drink> f = Flux.fromIterable(drinks.values());
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(f, Drink.class);
    }

    public Mono<ServerResponse> listUsers(ServerRequest request) {
        Flux<User> f = Flux.fromIterable(users.values());
        return ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(f, User.class);
    }

    public Mono<ServerResponse> purchase(ServerRequest request) {
        Mono<PurchaseRequest> body = request.bodyToMono(PurchaseRequest.class);

        return body.flatMap(req -> {
            User user = users.get(req.getUserId());
            if (user == null) {
                return ServerResponse.badRequest()
                        .body(BodyInserters.fromValue(new PurchaseResponse(false, "User not found", 0.0)));
            }
            List<String> ids = req.getDrinkIds();
            if (ids == null || ids.isEmpty()) {
                return ServerResponse.badRequest()
                        .body(BodyInserters.fromValue(new PurchaseResponse(false, "No drinks specified", user.getBalance())));
            }

            Map<String, Long> counts = ids.stream()
                    .collect(Collectors.groupingBy(d -> d, Collectors.counting()));

            synchronized (this) {
                for (Map.Entry<String, Long> e : counts.entrySet()) {
                    Drink d = drinks.get(e.getKey());
                    if (d == null) {
                        return ServerResponse.badRequest()
                                .body(BodyInserters.fromValue(new PurchaseResponse(false, "Drink " + e.getKey() + " not found", user.getBalance())));
                    }
                    if (d.getPortions() < e.getValue()) {
                        return ServerResponse.badRequest()
                                .body(BodyInserters.fromValue(new PurchaseResponse(false, "Not enough portions of " + d.getName(), user.getBalance())));
                    }
                    for (Map.Entry<String, Integer> ing : d.getRequiredIngredients().entrySet()) {
                        String ingName = ing.getKey();
                        int needPer = ing.getValue();
                        int totalNeed = needPer * e.getValue().intValue();
                        AtomicInteger stock = ingredientStock.get(ingName);
                        if (stock == null || stock.get() < totalNeed) {
                            return ServerResponse.badRequest()
                                    .body(BodyInserters.fromValue(new PurchaseResponse(false, "Not enough ingredient: " + ingName, user.getBalance())));
                        }
                    }
                }

                double total = counts.entrySet().stream()
                        .mapToDouble(en -> {
                            Drink d = drinks.get(en.getKey());
                            return d.getPrice() * en.getValue();
                        }).sum();

                if (user.getBalance() < total) {
                    return ServerResponse.badRequest()
                            .body(BodyInserters.fromValue(new PurchaseResponse(false, "Insufficient balance", user.getBalance())));
                }

                user.setBalance(user.getBalance() - total);
                for (Map.Entry<String, Long> e : counts.entrySet()) {
                    Drink d = drinks.get(e.getKey());
                    d.setPortions(d.getPortions() - e.getValue().intValue());
                    for (Map.Entry<String, Integer> ing : d.getRequiredIngredients().entrySet()) {
                        String ingName = ing.getKey();
                        AtomicInteger stock = ingredientStock.get(ingName);
                        stock.addAndGet(- ing.getValue() * e.getValue().intValue());
                    }
                }

                PurchaseResponse response = new PurchaseResponse(true, "Purchase successful", user.getBalance());
                return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(BodyInserters.fromValue(response));
            }
        });
    }

    public Mono<ServerResponse> adminRefill(ServerRequest request) {
        Mono<Map> body = request.bodyToMono(Map.class);
        return body.flatMap(map -> {
            Object drinkIdObj = map.get("drinkId");
            if (drinkIdObj != null) {
                String id = drinkIdObj.toString();
                int add = map.getOrDefault("addPortions", 1) instanceof Number ?
                        ((Number) map.getOrDefault("addPortions", 1)).intValue() :
                        Integer.parseInt(map.getOrDefault("addPortions", "1").toString());
                Drink d = drinks.get(id);
                if (d == null) {
                    return ServerResponse.badRequest().body(BodyInserters.fromValue(Map.of("result", "drink not found")));
                }
                d.setPortions(d.getPortions() + add);
                return ServerResponse.ok().body(BodyInserters.fromValue(Map.of("result", "ok", "drink", id, "portions", d.getPortions())));
            }

            Object ingObj = map.get("ingredient");
            if (ingObj != null) {
                String ingName = ingObj.toString();
                int add = map.getOrDefault("add", 1) instanceof Number ?
                        ((Number) map.getOrDefault("add", 1)).intValue() :
                        Integer.parseInt(map.getOrDefault("add", "1").toString());
                ingredientStock.computeIfAbsent(ingName, k -> new AtomicInteger(0)).addAndGet(add);
                return ServerResponse.ok().body(BodyInserters.fromValue(Map.of("result", "ok", "ingredient", ingName, "quantity", ingredientStock.get(ingName).get())));
            }

            return ServerResponse.badRequest().body(BodyInserters.fromValue(Map.of("result", "nothing to refill")));
        });
    }

    public Mono<ServerResponse> getIngredientStock(ServerRequest request) {
        Map<String, Integer> copy = ingredientStock.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().get()));
        return ServerResponse.ok().contentType(MediaType.APPLICATION_JSON).body(BodyInserters.fromValue(copy));
    }
}
