package com.alibaba.ai.monitor.controller;

import com.alibaba.ai.monitor.service.MonitorOpsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/monitor")
@RequiredArgsConstructor
public class MonitorOpsController {

    private final MonitorOpsService monitorOpsService;

    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        return monitorOpsService.healthCheck();
    }

    @GetMapping("/metrics")
    public Map<String, Object> getMetrics() {
        return monitorOpsService.getMetrics();
    }

    @GetMapping("/logs")
    public Map<String, Object> getLogs(@RequestParam(defaultValue = "100") int limit) {
        return monitorOpsService.getLogs(limit);
    }

    @GetMapping("/system-info")
    public Map<String, Object> getSystemInfo() {
        return monitorOpsService.getSystemInfo();
    }

    @PostMapping("/alert/{id}/ack")
    public void acknowledgeAlert(@PathVariable Long id) {
        monitorOpsService.acknowledgeAlert(id);
    }

    @GetMapping("/alerts")
    public Map<String, Object> getAlerts() {
        return monitorOpsService.getAlerts();
    }

    @PostMapping("/gc")
    public void triggerGC() {
        monitorOpsService.triggerGC();
    }

    @GetMapping("/thread-dump")
    public String getThreadDump() {
        return monitorOpsService.getThreadDump();
    }

    @GetMapping("/memory")
    public Map<String, Object> getMemoryInfo() {
        return monitorOpsService.getMemoryInfo();
    }

    @GetMapping("/cache/stats")
    public Map<String, Object> getCacheStats() {
        return monitorOpsService.getCacheStats();
    }

    @DeleteMapping("/cache/{cacheName}")
    public void clearCache(@PathVariable String cacheName) {
        monitorOpsService.clearCache(cacheName);
    }
}
