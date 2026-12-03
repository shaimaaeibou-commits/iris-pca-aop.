package com.odev;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PerformanceMetric {
    private final String methodName;
    private final double durationMs;
    private final double memoryUsedKb;
    private final String status;
    private final String timestamp;

    private static final List<PerformanceMetric> metrics = new ArrayList<>();

    public PerformanceMetric(String methodName, double durationMs, double memoryUsedKb, String status) {
        this.methodName = methodName;
        this.durationMs = durationMs;
        this.memoryUsedKb = memoryUsedKb;
        this.status = status;
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public static void addMetric(PerformanceMetric metric) {
        metrics.add(metric);
    }

    public static void printSummaryTable() {
        System.out.println("\n=================================================================================");
        System.out.println("📊 AOP PERFORMANS METRİKLERİ ÖZET RAPORU");
        System.out.println("=================================================================================");
        System.out.printf("%-25s | %-12s | %-15s | %-10s | %-10s%n",
                "Metod Adı", "Süre (ms)", "Bellek (KB)", "Durum", "Saat");
        System.out.println("---------------------------------------------------------------------------------");
        for (PerformanceMetric m : metrics) {
            System.out.printf("%-25s | %-12.4f | %-15.2f | %-10s | %-10s%n",
                    m.methodName, m.durationMs, m.memoryUsedKb, m.status, m.timestamp);
        }
        System.out.println("=================================================================================\n");
    }
}