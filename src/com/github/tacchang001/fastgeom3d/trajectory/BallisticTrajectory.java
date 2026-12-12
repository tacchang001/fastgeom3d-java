package com.github.tacchang001.fastgeom3d.core;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Segment3D;
import java.util.List;

/**
 * 弾道線モデル。
 * 単一線分（始点→終点）でも、折れ線（複数区間の点列）でも統一的に扱える構成。
 */
public record BallisticTrajectory(List<Point3D> points, RangePolicy rangePolicy) {
    public BallisticTrajectory {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("Trajectory requires at least 2 points");
        }
        points = List.copyOf(points);
        if (rangePolicy instanceof RangePolicy.FlatPlane50Km flat) {
            flat.validate(totalHorizontalDistance(points));
        }
    }

    public static BallisticTrajectory ofSegment(Point3D start, Point3D end) {
        return new BallisticTrajectory(List.of(start, end), new RangePolicy.FlatPlane50Km());
    }

    public Point3D start() {
        return points.getFirst();
    }

    public Point3D end() {
        return points.getLast();
    }

    public List<Segment3D> segments() {
        var result = new java.util.ArrayList<Segment3D>(points.size() - 1);
        for (int i = 0; i < points.size() - 1; i++) {
            result.add(new Segment3D(points.get(i), points.get(i + 1)));
        }
        return List.copyOf(result);
    }

    private static double totalHorizontalDistance(List<Point3D> pts) {
        double sum = 0.0;
        for (int i = 0; i < pts.size() - 1; i++) {
            sum += pts.get(i).xy().distanceTo(pts.get(i + 1).xy());
        }
        return sum;
    }
}
