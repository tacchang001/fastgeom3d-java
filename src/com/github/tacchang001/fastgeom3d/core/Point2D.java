package com.github.tacchang001.fastgeom3d.core;

public record Point2D(double x, double y) {
    public double distanceTo(Point2D other) {
        return Math.hypot(other.x - x, other.y - y);
    }
}
