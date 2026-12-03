package com.odev;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private interface CheckedSupplier<T> {
        T get() throws Exception;
    }

    private interface CheckedRunnable {
        void run() throws Exception;
    }

    private static <T> T measureAndRun(String methodName, CheckedSupplier<T> action) throws Exception {
        Runtime runtime = Runtime.getRuntime();
        long memoryBefore = runtime.totalMemory() - runtime.freeMemory();
        long startTime = System.nanoTime();
        String status = "Başarılı";
        try {
            return action.get();
        } catch (Exception e) {
            status = "Hatalı";
            throw e;
        } finally {
            long endTime = System.nanoTime();
            long memoryAfter = runtime.totalMemory() - runtime.freeMemory();
            double durationMs = (endTime - startTime) / 1_000_000.0;
            double memoryUsedKb = Math.max(0, (memoryAfter - memoryBefore) / 1024.0);
            PerformanceMetric.addMetric(new PerformanceMetric(methodName, durationMs, memoryUsedKb, status));
        }
    }

    private static void measureAndRunVoid(String methodName, CheckedRunnable action) throws Exception {
        measureAndRun(methodName, () -> {
            action.run();
            return null;
        });
    }

    public static void main(String[] args) {
        File oldLog = new File("pca_aop_execution.log");
        if (oldLog.exists() && !oldLog.delete()) {
            LOGGER.warning("Eski log dosyasi silinemedi: pca_aop_execution.log");
        }

        IrisPCAProcessor processor = new IrisPCAProcessor();

        try {
            double[][] rawData = measureAndRun("loadAndInspectDataset",
                    () -> processor.loadAndInspectDataset("iris.csv"));

            double[][] standardizedData = measureAndRun("preprocessData",
                    () -> processor.preprocessData(rawData));

            double[][] pcaResult = measureAndRun("applyPCA",
                    () -> processor.applyPCA(standardizedData, 2));

            measureAndRunVoid("visualizeResults",
                    () -> processor.visualizeResults(pcaResult, "iris_pca_sonuc.png"));

            System.out.println("\n--- AOP HATA YAKALAMA TESTİ BAŞLATILIYOR ---");
            try {
                double[][] corruptedData = {{5.1, Double.NaN, 1.4, 0.2}};
                measureAndRun("preprocessData (Test)",
                        () -> processor.preprocessData(corruptedData));
            } catch (IllegalArgumentException e) {
                System.out.println("Test Basarili: Bozuk veri engellendi ve loglandi.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Calisma sirasinda beklenmeyen bir hata olustu", e);
        } finally {
            PerformanceMetric.printSummaryTable();
        }
    }
}