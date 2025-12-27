package org.example.service;

import org.example.model.Song;

import java.util.*;
import java.util.stream.Collectors;

public class AnalyticsService {

    // Класс для представления точки в двумерном пространстве (рейтинг, длительность)
    private static class Point {
        double rating; // рейтинг
        double duration; // длительность в секундах
        int cluster; // Номер кластера

        Point(double rating, double duration) {
            this.rating = rating;
            this.duration = duration;
            this.cluster = -1; // Изначально не принадлежит ни одному кластеру
        }

        double distanceTo(Point other) {
            return Math.sqrt(Math.pow(this.rating - other.rating, 2) + Math.pow(this.duration - other.duration, 2));
        }
    }

    // Класс для представления кластера
    private static class Cluster {
        Point centroid;
        List<Point> points;

        Cluster(Point centroid) {
            this.centroid = centroid;
            this.points = new ArrayList<>();
        }

        void addPoint(Point point) {
            points.add(point);
            point.cluster = this.hashCode(); // Устанавливаем номер кластера
        }

        void clearPoints() {
            points.clear();
        }

        void updateCentroid() {
            if (points.isEmpty()) return;
            double sumRating = points.stream().mapToDouble(p -> p.rating).sum();
            double sumDuration = points.stream().mapToDouble(p -> p.duration).sum();
            centroid.rating = sumRating / points.size();
            centroid.duration = sumDuration / points.size();
        }

        int getSize() {
            return points.size();
        }
    }


    public List<Cluster> performKMeansClustering(List<Song> songs, int k) {
        if (songs == null || songs.isEmpty() || k <= 0) {
            return new ArrayList<>();
        }

        // Преобразуем песни в точки
        List<Point> points = songs.stream()
                .map(song -> new Point(song.getRating(), song.getDurationInSeconds()))
                .collect(Collectors.toList());

        // Инициализация кластеров с случайными центроидами
        List<Cluster> clusters = new ArrayList<>();
        Random random = new Random();

        for (int i = 0; i < k; i++) {
            int randomIndex = random.nextInt(points.size());
            Point randomPoint = points.get(randomIndex);
            clusters.add(new Cluster(new Point(randomPoint.rating, randomPoint.duration)));
        }

        boolean changed = true;
        int maxIterations = 100;
        int iteration = 0;

        while (changed && iteration < maxIterations) {
            iteration++;

            // Очистка точек в кластерах
            for (Cluster cluster : clusters) {
                cluster.clearPoints();
            }

            // Назначение каждой точки ближайшему кластеру
            for (Point point : points) {
                Cluster closestCluster = null;
                double minDistance = Double.MAX_VALUE;

                for (Cluster cluster : clusters) {
                    double distance = point.distanceTo(cluster.centroid);
                    if (distance < minDistance) {
                        minDistance = distance;
                        closestCluster = cluster;
                    }
                }

                if (closestCluster != null) {
                    closestCluster.addPoint(point);
                }
            }

            // Обновление центроидов
            changed = false;
            for (Cluster cluster : clusters) {
                Point oldCentroid = new Point(cluster.centroid.rating, cluster.centroid.duration);
                cluster.updateCentroid();
                if (oldCentroid.distanceTo(cluster.centroid) > 0.001) { // Порог изменения
                    changed = true;
                }
            }
        }

        System.out.println("Кластеризация завершена за " + iteration + " итераций.");
        return clusters;
    }


    public String getClusteringReport(List<Cluster> clusters) {
        StringBuilder report = new StringBuilder();
        report.append("=== Отчет по кластеризации песен ===\n");
        report.append("Количество кластеров: ").append(clusters.size()).append("\n\n");

        for (int i = 0; i < clusters.size(); i++) {
            Cluster cluster = clusters.get(i);
            report.append("Кластер ").append(i + 1).append(":\n");
            report.append("  Центроид: Рейтинг=").append(String.format("%.2f", cluster.centroid.rating))
                    .append(", Длительность=").append(String.format("%.2f", cluster.centroid.duration)).append(" сек\n");
            report.append("  Размер кластера: ").append(cluster.getSize()).append(" песен\n");
            report.append("\n");
        }

        return report.toString();
    }
}