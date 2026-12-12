package com.github.tacchang001.fastgeom3d.core;

public record Point3D(double x, double y, double z) {
    public Point2D xy() {
        return new Point2D(x, y);
    }

    public double distanceTo(Point3D other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double dz = other.z - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}