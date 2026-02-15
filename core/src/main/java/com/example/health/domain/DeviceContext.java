package com.example.health.domain;

public class DeviceContext {
    private String deviceType;
    private String operatingSystem;
    private String appVersion;

    public DeviceContext() {
    }

    public DeviceContext(String deviceType, String operatingSystem, String appVersion) {
        this.deviceType = deviceType;
        this.operatingSystem = operatingSystem;
        this.appVersion = appVersion;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public void setOperatingSystem(String operatingSystem) {
        this.operatingSystem = operatingSystem;
    }

    public String getAppVersion() {
        return appVersion;
    }

    public void setAppVersion(String appVersion) {
        this.appVersion = appVersion;
    }
}
