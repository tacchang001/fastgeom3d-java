package com.github.tacchang001.fastgeom3d.core;

/**
 * 3D線分。t=0が始点、t=1が終点になる正規化パラメータを共通にする。
 *
 * @param start 始点
 * @param end 終点
 */
public record Segment3D(Point3D start, Point3D end) {
    /**
     * 始点から終点への差分ベクトルを返す。
     *
     * @return 差分ベクトル
     */
    public Point3D delta() {
        return end.subtract(start);
    }

    /**
     * 正規化パラメータtで線分上の点を求める。
     *
     * @param t 始点を0、終点を1とする値
     * @return 線分上の点
     */
    public Point3D at(double t) {
        return start.addScaled(delta(), t);
    }

    /**
     * XY投影の線分長を返す。50km範囲の検証はこの水平距離を使う。
     *
     * @return 水平距離
     */
    public double horizontalLength() {
        // 50km範囲の検証は地形や高度ではなく、水平距離で行う。
        return start.xy().distanceTo(end.xy());
    }
}
