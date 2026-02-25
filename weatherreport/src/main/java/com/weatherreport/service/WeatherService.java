package com.weatherreport.service;


import com.weatherreport.dto.TemperatureStats;
import com.weatherreport.model.Weather;
import com.weatherreport.repository.WeatherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Sort;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WeatherService {

    private final WeatherRepository weatherRepository;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd");

    public String uploadWeather(MultipartFile file) {

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        List<Weather> batch = new ArrayList<>();
        int count = 0;

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(file.getInputStream()))) {

            String line;
            reader.readLine();

            while ((line = reader.readLine()) != null) {

                String[] cols = line.split(",");

                String rawDate = cols[0].split("-")[0];
                LocalDate date = LocalDate.parse(rawDate, DATE_FORMAT);

                String condition = cols[1];

                Double humidity = parseDouble(cols[6]);
                Double pressure = parseDouble(cols[8]);
                Double temperature = parseDouble(cols[11]);

                Weather weather = new Weather();
                weather.setDate(date);
                weather.setCondition(condition);
                weather.setHumidity(humidity);
                weather.setPressure(pressure);
                weather.setTemperature(temperature);

                batch.add(weather);
                count++;

                if (batch.size() == 1000) {
                    weatherRepository.saveAll(batch);
                    batch.clear();
                }
            }

            if (!batch.isEmpty()) {
                weatherRepository.saveAll(batch);
            }

        } catch (Exception e) {
            throw new RuntimeException("Error processing CSV: " + e.getMessage());
        }

        return "Saved records: " + count;
    }

    private Double parseDouble(String value) {
        if (value == null || value.equals("-9999") || value.isBlank()) {
            return null;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return null;
        }

    }
    public Page<Weather> getWeatherByDate(LocalDate date) {
        Pageable pageable = PageRequest.of(0, 10, Sort.by("date").ascending());
        return weatherRepository.findByDate(date, pageable);
    }
    public Map<String, TemperatureStats> getYearlyStats(int year) {

        LocalDate start = LocalDate.of(year, 1, 1);
        LocalDate end = LocalDate.of(year, 12, 31);

        List<Weather> data = weatherRepository.findByDateBetween(start, end);

        return data.stream()
                .filter(w -> w.getTemperature() != null)
                .collect(Collectors.groupingBy(
                        w -> w.getDate().getMonth().name(),
                        Collectors.collectingAndThen(
                                Collectors.mapping(Weather::getTemperature, Collectors.toList()),
                                this::calculateStats
                        )
                ));
    }

    private TemperatureStats calculateStats(List<Double> temps) {

        if (temps.isEmpty()) {
            return new TemperatureStats(null, null, null);
        }

        temps.sort(Double::compareTo);

        double min = temps.get(0);
        double max = temps.get(temps.size() - 1);

        double median;
        int size = temps.size();

        if (size % 2 == 0) {
            median = (temps.get(size/2 - 1) + temps.get(size/2)) / 2.0;
        } else {
            median = temps.get(size/2);
        }

        return new TemperatureStats(min, median, max);
    }

}