package com.alibaba.ai.monitor.service;

import java.util.Map;

public interface MonitorOpsService {

    Map<String, Object> healthCheck();

    Map<String, Object> getMetrics();

    Map<String, Object> getLogs(int limit);

    Map<String, Object> getSystemInfo();

    void acknowledgeAlert(Long id);

    Map<String, Object> getAlerts();

    void triggerGC();

    String getThreadDump();

    Map<String, Object> getMemoryInfo();

    Map<String, Object> getCacheStats();

    void clearCache(String cacheName);
}
