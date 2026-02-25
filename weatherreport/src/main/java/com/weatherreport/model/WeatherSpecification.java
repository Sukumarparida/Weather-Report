package com.weatherreport.model;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

public class WeatherSpecification {

    public static Specification<Weather> filter(
            LocalDate date,
            Double minTemp,
            Double maxTemp
    ) {
        return (root, query, cb) -> {

            var predicates = cb.conjunction();

            if (date != null) {
                predicates = cb.and(predicates,
                        cb.equal(root.get("date"), date));
            }

            if (minTemp != null) {
                predicates = cb.and(predicates,
                        cb.greaterThanOrEqualTo(root.get("temperature"), minTemp));
            }

            if (maxTemp != null) {
                predicates = cb.and(predicates,
                        cb.lessThanOrEqualTo(root.get("temperature"), maxTemp));
            }

            return predicates;
        };
    }
}