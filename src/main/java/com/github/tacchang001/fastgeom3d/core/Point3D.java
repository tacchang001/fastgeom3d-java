package com.github.tacchang001.fastgeom3d.core;

/**
 * 局所3D座標。x/yは平面メートル、zは高さメートルとして扱う。
 *
 * @param x X座標
 * @param y Y座標
 * @param z 高さ
 */
public record Point3D(double x, double y, double z) {
    /**
     * 高さを捨てて水平XY座標を返す。
     *
     * @return XY投影
     */
    public Point2D xy() {
        // 2D判定では高さを捨て、水平投影のみを使う。
        return new Point2D(x, y);
    }

    /**
     * この点に別の点を加算する。
     *
     * @param other 加算する点
     * @return 加算結果
     */
    public Point3D add(Point3D other) {
        return new Point3D(x + other.x, y + other.y, z + other.z);
    }

    /**
     * この点から別の点を減算する。
     *
     * @param other 減算する点
     * @return 減算結果
     */
    public Point3D subtract(Point3D other) {
        return new Point3D(x - other.x, y - other.y, z - other.z);
    }

    /**
     * この点からスケール済みの差分を加える。
     *
     * @param delta 加える差分
     * @param scale 差分に掛ける倍率
     * @return 加算結果
     */
    public Point3D addScaled(Point3D delta, double scale) {
        return new Point3D(
            x + delta.x * scale,
            y + delta.y * scale,
            z + delta.z * scale
        );
    }

    /**
     * 2つの点の内積を返す。
     *
     * @param other 対になる点
     * @return 内積
     */
    public double dot(Point3D other) {
        return x * other.x + y * other.y + z * other.z;
    }

    /**
     * 原点からの距離の二乗を返す。
     *
     * @return 距離の二乗
     */
    public double lengthSquared() {
        return x * x + y * y + z * z;
    }

    /**
     * 別の点までの3D距離を返す。
     *
     * @param other 対になる点
     * @return 3D距離
     */
    public double distanceTo(Point3D other) {
        // 3D距離は球・半球の境界判定に使う。
        return Math.sqrt(subtract(other).lengthSquared());
    }
}