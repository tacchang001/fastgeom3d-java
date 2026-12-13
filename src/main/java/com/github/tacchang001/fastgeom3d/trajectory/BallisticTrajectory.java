package com.github.tacchang001.fastgeom3d.trajectory;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Segment3D;
import java.util.List;

/**
 * 弾道線モデル。単一線分と複数区間の折れ線を同じ点列で表現する。
 * 座標は50km以内の局所平面を前提とし、水平距離だけをRangePolicyで検証する。
 *
 * @param points 弾道点列
 * @param rangePolicy 距離範囲の方針
 */
public record BallisticTrajectory(List<Point3D> points, RangePolicy rangePolicy) {
    /**
     * 点列を不変リスト化し、点数と範囲方針を検証する。
     *
     * @throws IllegalArgumentException 点列が不足、方針がnull、または水平距離が上限超過の場合
     */
    public BallisticTrajectory {
        if (points == null || points.size() < 2) {
            throw new IllegalArgumentException("Trajectory requires at least 2 points");
        }
        if (rangePolicy == null) {
            throw new IllegalArgumentException("Range policy must not be null");
        }
        // 呼び出し元が後から点列を変更しても弾道の不変性を保つ。
        points = List.copyOf(points);
        if (rangePolicy instanceof RangePolicy.FlatPlane50Km flat) {
            flat.validate(totalHorizontalDistance(points));
        }
    }

    /**
     * 始点から終点への単一線分を作る。
     *
     * @param start 始点
     * @param end 終点
     * @return 50km平面方針を持つ弾道
     */
    public static BallisticTrajectory ofSegment(Point3D start, Point3D end) {
        return new BallisticTrajectory(List.of(start, end), new RangePolicy.FlatPlane50Km());
    }

    /**
     * 弾道の始点を返す。
     *
     * @return 始点
     */
    public Point3D start() {
        return points.getFirst();
    }

    /**
     * 弾道の終点を返す。
     *
     * @return 終点
     */
    public Point3D end() {
        return points.getLast();
    }

    /**
     * 隣接点列から区間線分の不変リストを生成する。
     *
     * @return 区間線分のリスト
     */
    public List<Segment3D> segments() {
        // 交差判定は区間番号を保持するため、隣接点から線分を生成する。
        var result = new java.util.ArrayList<Segment3D>(points.size() - 1);
        for (int i = 0; i < points.size() - 1; i++) {
            result.add(new Segment3D(points.get(i), points.get(i + 1)));
        }
        return List.copyOf(result);
    }

    /**
     * 全区間の水平距離を合計する。
     *
     * @param pts 弾道点列
     * @return 合計水平距離
     */
    private static double totalHorizontalDistance(List<Point3D> pts) {
        // 折れ線では区間距離を合計し、全体の水平移動量を範囲上限と比較する。
        double sum = 0.0;
        for (int i = 0; i < pts.size() - 1; i++) {
            sum += pts.get(i).xy().distanceTo(pts.get(i + 1).xy());
        }
        return sum;
    }
}
