package com.odev;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Aspect
public class MonitoringAspect {

    private static final String LOG_FILE = "pca_aop_execution.log";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private synchronized void log(String level, String message) {
        String time = LocalDateTime.now().format(FORMATTER);
        String logLine = String.format("%s | [%s] | %s", time, level, message);
        System.out.println(logLine);
        try (PrintWriter out = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            out.println(logLine);
        } catch (IOException e) {
            System.err.println("Log dosyasına yazılamadı: " + e.getMessage());
        }
    }

    @Before("execution(* com.odev.IrisPCAProcessor.*(..)) && args(data,..)")
    public void validateInputData(JoinPoint joinPoint, double[][] data) {
        String methodName = joinPoint.getSignature().getName();
        if (data == null || data.length == 0 || data[0].length == 0) {
            log("ERROR", "VERİ DOĞRULAMA HATASI (" + methodName + "): Veri seti boş!");
            throw new IllegalArgumentException("Girdi veri seti boş olamaz!");
        }
        for (int i = 0; i < data.length; i++) {
            for (int j = 0; j < data[i].length; j++) {
                if (Double.isNaN(data[i][j]) || Double.isInfinite(data[i][j])) {
                    log("ERROR", "VERİ DOĞRULAMA HATASI (" + methodName + "): Geçersiz (NaN/Infinite) değer tespit edildi! Satır: " + i);
                    throw new IllegalArgumentException("Veri setinde bozuk (NaN) değer bulunuyor!");
                }
            }
        }
        log("INFO", "DOĞRULAMA BAŞARILI -> '" + methodName + "' için veri boyutu: " + data.length + "x" + data[0].length);
    }

    @Around("execution(* com.odev.IrisPCAProcessor.*(..))")
    public Object monitorMethodExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        log("INFO", "BAŞLADI -> '" + methodName + "' metodu çağrıldı.");

        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();
        String status = "Başarılı";

        try {
            Object result = joinPoint.proceed();
            log("INFO", "TAMAMLANDI -> '" + methodName + "' başarıyla tamamlandı.");
            return result;
        } catch (Exception e) {
            status = "Hatalı";
            log("CRITICAL", "HATA YAKALANDI (" + methodName + "): " + e.getClass().getSimpleName() + " - " + e.getMessage());
            throw e;
        } finally {
            long endTime = System.nanoTime();
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();

            double durationMs = (endTime - startTime) / 1_000_000.0;
            double memoryUsedKb = Math.max(0, (memoryAfter - memoryBefore) / 1024.0);

            PerformanceMetric.addMetric(new PerformanceMetric(methodName, durationMs, memoryUsedKb, status));
            log("METRIC", String.format("'%s' | Süre: %.4f ms | Bellek Farkı: %.2f KB", methodName, durationMs, memoryUsedKb));
        }
    }
}