package ru.academit.shestialtynov.countriesjson_main;

import ru.academit.shestialtynov.countriesjson.Country;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.InputStream;

public class Main {
    public static void main(String[] args) {
        try {
            InputStream inputStream = Main.class.getClassLoader().getResourceAsStream("countries.json");

            if (inputStream == null) {
                System.out.println("Файл countries.json не найден в папке resources!");
                return;
            }

            ObjectMapper mapper = new ObjectMapper();
            List<Country> countries = mapper.readValue(inputStream, new TypeReference<>() {
            });

            long totalPopulation = countries.stream()
                    .mapToLong(Country::getPopulation)
                    .sum();
            System.out.println("Суммарное население равно " + totalPopulation + " человек");

            Map<String, String> currencyNames = new HashMap<>();

            countries.stream()
                    .filter(c -> c.getCurrencies() != null)
                    .flatMap(c -> c.getCurrencies().stream())
                    .forEach(c -> currencyNames.putIfAbsent(c.getCode(), c.getName()));

            System.out.println("Перечень валют: " + currencyNames.values());

            mapper.writeValue(
                    new File("result.json"),
                    countries.stream()
                            .filter(p -> p.getPopulation() >= 1000000)
                            .collect(Collectors.toList())
            );
            System.out.println("Создан файл JSON со странами с населением более 1 000 000 человек");
        } catch (Exception e) {
            System.out.println("Произошла ошибка: " + e.getMessage());
        }
    }
}