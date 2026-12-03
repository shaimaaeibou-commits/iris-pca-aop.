package com.odev;

import org.apache.commons.math3.linear.EigenDecomposition;
import org.apache.commons.math3.linear.MatrixUtils;
import org.apache.commons.math3.linear.RealMatrix;
import org.apache.commons.math3.stat.correlation.Covariance;
import org.apache.commons.math3.stat.descriptive.SummaryStatistics;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class IrisPCAProcessor {

    private final List<String> labels = new ArrayList<>();
    private double[] explainedVarianceRatio;

    public double[][] loadAndInspectDataset(String resourcePath) throws Exception {
        List<double[]> rows = new ArrayList<>();
        labels.clear();

        InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
        if (is == null) {
            throw new RuntimeException("Veri dosyası bulunamadı: " + resourcePath);
        }

        try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
            String line;
            boolean isHeader = true;
            while ((line = br.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");
                double[] features = new double[4];
                for (int i = 0; i < 4; i++) {
                    features[i] = Double.parseDouble(parts[i].trim());
                }
                rows.add(features);
                labels.add(parts[4].trim());
            }
        }

        double[][] data = rows.toArray(new double[0][]);

        System.out.println("\n--- İRİS VERİ SETİ KAPSAMI VE ÖZETİ ---");
        System.out.println("Toplam Örnek (Satır) Sayısı: " + data.length);
        System.out.println("Öznitelik (Sütun) Sayısı: 4 (SepalLength, SepalWidth, PetalLength, PetalWidth)");
        System.out.println("Hedef Sınıflar: Iris-setosa (50), Iris-versicolor (50), Iris-virginica (50)");
        System.out.println("----------------------------------------\n");

        return data;
    }

    public double[][] preprocessData(double[][] rawData) {
        int rows = rawData.length;
        int cols = rawData[0].length;
        double[][] standardized = new double[rows][cols];

        for (int j = 0; j < cols; j++) {
            SummaryStatistics stats = new SummaryStatistics();
            for (int i = 0; i < rows; i++) {
                stats.addValue(rawData[i][j]);
            }
            double mean = stats.getMean();
            double std = stats.getStandardDeviation();

            for (int i = 0; i < rows; i++) {
                standardized[i][j] = (rawData[i][j] - mean) / std;
            }
        }
        return standardized;
    }

    public double[][] applyPCA(double[][] standardizedData, int targetComponents) {
        RealMatrix matrix = MatrixUtils.createRealMatrix(standardizedData);
        Covariance covariance = new Covariance(matrix);
        RealMatrix covMatrix = covariance.getCovarianceMatrix();

        EigenDecomposition eigen = new EigenDecomposition(covMatrix);
        double[] eigenValues = eigen.getRealEigenvalues();

        double totalVariance = 0;
        for (double val : eigenValues) totalVariance += val;

        explainedVarianceRatio = new double[targetComponents];
        System.out.println("\n--- PCA ANALİZ SONUÇLARI ---");
        for (int i = 0; i < targetComponents; i++) {
            explainedVarianceRatio[i] = (eigenValues[i] / totalVariance) * 100.0;
            System.out.printf("Temel Bileşen %d (PC%d) Açıklanan Varyans: %%%.2f%n", (i + 1), (i + 1), explainedVarianceRatio[i]);
        }
        System.out.printf("Toplam Korunan Bilgi (Varyans): %%%.2f%n", (explainedVarianceRatio[0] + explainedVarianceRatio[1]));
        System.out.println("----------------------------\n");

        RealMatrix projectionMatrix = MatrixUtils.createRealMatrix(standardizedData[0].length, targetComponents);
        for (int i = 0; i < targetComponents; i++) {
            projectionMatrix.setColumnVector(i, eigen.getEigenvector(i));
        }

        RealMatrix pcaResult = matrix.multiply(projectionMatrix);
        return pcaResult.getData();
    }

    public void visualizeResults(double[][] pcaData, String outputImagePath) throws Exception {
        XYSeries setosa = new XYSeries("Iris-setosa");
        XYSeries versicolor = new XYSeries("Iris-versicolor");
        XYSeries virginica = new XYSeries("Iris-virginica");

        for (int i = 0; i < pcaData.length; i++) {
            String label = labels.get(i);
            if (label.contains("setosa")) {
                setosa.add(pcaData[i][0], pcaData[i][1]);
            } else if (label.contains("versicolor")) {
                versicolor.add(pcaData[i][0], pcaData[i][1]);
            } else {
                virginica.add(pcaData[i][0], pcaData[i][1]);
            }
        }

        XYSeriesCollection dataset = new XYSeriesCollection();
        dataset.addSeries(setosa);
        dataset.addSeries(versicolor);
        dataset.addSeries(virginica);

        String xLabel = String.format("PC1 (%%%.2f Varyans)", explainedVarianceRatio[0]);
        String yLabel = String.format("PC2 (%%%.2f Varyans)", explainedVarianceRatio[1]);

        JFreeChart scatterPlot = ChartFactory.createScatterPlot(
                "Iris Veri Seti - PCA (Temel Bileşenler Analizi) Sonucu",
                xLabel,
                yLabel,
                dataset,
                PlotOrientation.VERTICAL,
                true, true, false
        );

        ChartUtils.saveChartAsPNG(new File(outputImagePath), scatterPlot, 900, 650);
        System.out.println("PCA grafiği başarıyla kaydedildi: " + outputImagePath);
    }
}