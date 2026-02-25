package com.weatherreport.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TemperatureStats {
    private Double min;
    private Double median;
    private Double max;
}