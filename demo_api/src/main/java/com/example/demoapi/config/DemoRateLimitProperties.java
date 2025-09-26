package com.example.demoapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "demo.rate-limit")
public class DemoRateLimitProperties {
    private String headerName = "X-User-Id";
    private boolean requireHeader = false;
    private String fallbackKey = "ANON";
    private int missingHeaderStatus = 401;
    private List<String> protectedPaths = new ArrayList<>(List.of("/api/**"));

    public String getHeaderName() { return headerName; }
    public void setHeaderName(String headerName) { this.headerName = headerName; }

    public boolean isRequireHeader() { return requireHeader; }
    public void setRequireHeader(boolean requireHeader) { this.requireHeader = requireHeader; }

    public String getFallbackKey() { return fallbackKey; }
    public void setFallbackKey(String fallbackKey) { this.fallbackKey = fallbackKey; }

    public int getMissingHeaderStatus() { return missingHeaderStatus; }
    public void setMissingHeaderStatus(int missingHeaderStatus) { this.missingHeaderStatus = missingHeaderStatus; }

    public List<String> getProtectedPaths() { return protectedPaths; }
    public void setProtectedPaths(List<String> protectedPaths) { this.protectedPaths = protectedPaths; }
}

