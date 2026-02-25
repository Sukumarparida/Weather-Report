package com.weatherreport.controller;

import com.weatherreport.dto.TemperatureStats;
import com.weatherreport.model.Weather;
import com.weatherreport.repository.WeatherRepository;
import com.weatherreport.service.WeatherService;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import static com.weatherreport.model.WeatherSpecification.filter;
import java.time.LocalDate;

import java.util.Map;

@RestController
@RequestMapping("/weather")
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;
    private final WeatherRepository weatherRepository;


    @GetMapping
    public Page<Weather> getWeather(
            @RequestParam(required = false) LocalDate date,
            @RequestParam(required = false) Double minTemp,
            @RequestParam(required = false) Double maxTemp,
            @RequestParam(defaultValue = "date") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {

        Sort sort = direction.equalsIgnoreCase("desc") ?
                Sort.by(sortBy).descending() :
                Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);

        return weatherRepository.findAll(
                filter(date, minTemp, maxTemp),
                pageable
        );
    }
    @GetMapping("/stats")
    public Map<String, TemperatureStats> getStats(
            @RequestParam int year
    ) {
        return weatherService.getYearlyStats(year);
    }

    @PostMapping("/upload")
    public ResponseEntity<String> upload(@RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(weatherService.uploadWeather(file));
    }
}
