package com.example.health.domain;

public class WeatherContext {
    private Double temperature;
    private Double humidity;
    private Double pressure;
    private Integer weatherCode;

    public WeatherContext() {
    }

    public WeatherContext(Double temperature, Double humidity, Double pressure, Integer weatherCode) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        this.weatherCode = weatherCode;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Double getHumidity() {
        return humidity;
    }

    public void setHumidity(Double humidity) {
        this.humidity = humidity;
    }

    public Double getPressure() {
        return pressure;
    }

    public void setPressure(Double pressure) {
        this.pressure = pressure;
    }

    public Integer getWeatherCode() {
        return weatherCode;
    }

    public void setWeatherCode(Integer weatherCode) {
        this.weatherCode = weatherCode;
    }
}
