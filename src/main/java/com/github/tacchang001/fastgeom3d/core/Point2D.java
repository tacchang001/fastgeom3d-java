package com.github.tacchang001.fastgeom3d.core;

/**
 * 50km以内の局所平面座標を表すXY点。x/yはメートル単位で、地球曲率は扱わない。
 *
 * @param x X座標
 * @param y Y座標
 */
public record Point2D(double x, double y) {
    /**
     * この点に別の点を加算する。
     *
     * @param other 加算する点
     * @return 加算結果
     */
    public Point2D add(Point2D other) {
        return new Point2D(x + other.x, y + other.y);
    }

    /**
     * この点から別の点を減算する。
     *
     * @param other 減算する点
     * @return 減算結果
     */
    public Point2D subtract(Point2D other) {
        return new Point2D(x - other.x, y - other.y);
    }

    /**
     * この点からスケール済みの差分を加える。
     *
     * @param delta 加える差分
     * @param scale 差分に掛ける倍率
     * @return 加算結果
     */
    public Point2D addScaled(Point2D delta, double scale) {
        return new Point2D(x + delta.x * scale, y + delta.y * scale);
    }

    /**
     * 2つの点の内積を返す。
     *
     * @param other 対になる点
     * @return 内積
     */
    public double dot(Point2D other) {
        return x * other.x + y * other.y;
    }

    /**
     * 2つの点の2D外積を返す。線分の向き判定に使用する。
     *
     * @param other 対になる点
     * @return 2D外積
     */
    public double cross(Point2D other) {
        // 2D外積は線分の向きや交差判定で符号を使う。
        return x * other.y - y * other.x;
    }

    /**
     * 原点からの距離の二乗を返す。
     *
     * @return 距離の二乗
     */
    public double lengthSquared() {
        return x * x + y * y;
    }

    /**
     * 原点からの距離を返す。
     *
     * @return 距離
     */
    public double length() {
        return Math.hypot(x, y);
    }

    /**
     * 別の点までの距離を返す。
     *
     * @param other 対になる点
     * @return 距離
     */
    public double distanceTo(Point2D other) {
        return Math.hypot(other.x - x, other.y - y);
    }

    /**
     * 別の点までの距離の二乗を返す。比較だけなら平方根を避けられる。
     *
     * @param other 対になる点
     * @return 距離の二乗
     */
    public double distanceSquaredTo(Point2D other) {
        // 比較だけなら平方根を避けられるため、距離の二乗を返す。
        double dx = other.x - x;
        double dy = other.y - y;
        return dx * dx + dy * dy;
    }
}