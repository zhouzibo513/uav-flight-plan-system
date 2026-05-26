package com.nuaa.uav.fpm.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 地理工具：WKT POLYGON 解析、多边形内点生成、射线法判定
 */
public class GeoUtil {

    /**
     * 解析 WKT POLYGON((lng1 lat1, lng2 lat2, ...)) 为顶点列表
     * 返回 List<double[]> 每个元素为 [lng, lat]
     */
    public static List<double[]> parsePolygonWkt(String wkt) {
        if (wkt == null || wkt.isBlank()) {
            return null;
        }
        String s = wkt.trim();
        // 兼容 POLYGON((...)) 和 ((...)) 格式
        int start = s.indexOf("((");
        int end = s.lastIndexOf("))");
        if (start < 0 || end < 0) {
            return null;
        }
        String coords = s.substring(start + 2, end);
        return parseCoordPairs(coords);
    }

    /**
     * 从逗号分隔的坐标字符串中解析顶点
     */
    private static List<double[]> parseCoordPairs(String coords) {
        List<double[]> points = new ArrayList<>();
        for (String pair : coords.split(",")) {
            String[] parts = pair.trim().split("\\s+");
            if (parts.length >= 2) {
                try {
                    double lng = Double.parseDouble(parts[0]);
                    double lat = Double.parseDouble(parts[1]);
                    points.add(new double[]{lng, lat});
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return points.size() >= 3 ? points : null;
    }

    /**
     * 在多边形内生成随机点（使用包围盒 + 射线法）
     */
    public static double[] randomPointInPolygon(List<double[]> polygon) {
        if (polygon == null || polygon.size() < 3) {
            return null;
        }

        // 计算包围盒
        double minLng = Double.MAX_VALUE, maxLng = -Double.MAX_VALUE;
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        for (double[] p : polygon) {
            if (p[0] < minLng) minLng = p[0];
            if (p[0] > maxLng) maxLng = p[0];
            if (p[1] < minLat) minLat = p[1];
            if (p[1] > maxLat) maxLat = p[1];
        }

        ThreadLocalRandom rng = ThreadLocalRandom.current();
        // 最多尝试 500 次
        for (int attempt = 0; attempt < 500; attempt++) {
            double lng = minLng + rng.nextDouble() * (maxLng - minLng);
            double lat = minLat + rng.nextDouble() * (maxLat - minLat);
            if (pointInPolygon(lng, lat, polygon)) {
                return new double[]{lng, lat};
            }
        }

        // 兜底：返回多边形第一个顶点
        return polygon.get(0).clone();
    }

    /**
     * 射线法判断点是否在多边形内
     */
    public static boolean pointInPolygon(double lng, double lat, List<double[]> polygon) {
        boolean inside = false;
        int n = polygon.size();
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = polygon.get(i)[0], yi = polygon.get(i)[1];
            double xj = polygon.get(j)[0], yj = polygon.get(j)[1];
            if ((yi > lat) != (yj > lat)
                    && lng < (xj - xi) * (lat - yi) / (yj - yi) + xi) {
                inside = !inside;
            }
        }
        return inside;
    }

    /**
     * 估算多边形近似半径（取包围盒短边的一半 × 系数），单位度
     * 用于确定合理的轨道半径避免飞出区域
     */
    public static double estimatePolygonRadius(List<double[]> polygon) {
        if (polygon == null || polygon.size() < 3) return 0;

        double minLng = Double.MAX_VALUE, maxLng = -Double.MAX_VALUE;
        double minLat = Double.MAX_VALUE, maxLat = -Double.MAX_VALUE;
        for (double[] p : polygon) {
            if (p[0] < minLng) minLng = p[0];
            if (p[0] > maxLng) maxLng = p[0];
            if (p[1] < minLat) minLat = p[1];
            if (p[1] > maxLat) maxLat = p[1];
        }

        double width = maxLng - minLng;
        double height = maxLat - minLat;
        // 取短边一半的 60% 作为安全半径
        return Math.min(width, height) * 0.3;
    }
}
