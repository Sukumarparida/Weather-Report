package com.weatherreport.repository;

import com.weatherreport.model.Weather;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.LocalDate;
import java.util.List;

public interface WeatherRepository
        extends JpaRepository<Weather, Long>,
        JpaSpecificationExecutor<Weather> {
    List<Weather> findByDateBetween(LocalDate start, LocalDate end);
    Page<Weather> findByDate(LocalDate date, Pageable pageable);
    Page<Weather> findByDateBetween(LocalDate start, LocalDate end, Pageable pageable);
    Page<Weather> findByTemperatureBetween(Double min, Double max, Pageable pageable);
}
