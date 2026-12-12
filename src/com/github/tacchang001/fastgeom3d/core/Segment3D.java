package com.github.tacchang001.fastgeom3d.core;

/** 3D線分（弾道の1区間としても利用） */
public record Segment3D(Point3D start, Point3D end) {
    public double length() {
        return start.distanceTo(end);
    }

    public double horizontalLength() {
        return start.xy().distanceTo(end.xy());
    }
}
