package ua.com.reactive.gr_403_reactive.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Drink {
    private String id;
    private String name;
    private double price;
    private int portions;
    private Map<String, Integer> requiredIngredients;
}
