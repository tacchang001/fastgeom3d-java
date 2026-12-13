package com.github.tacchang001.fastgeom3d.query;

import com.github.tacchang001.fastgeom3d.core.Tolerance;
import com.github.tacchang001.fastgeom3d.shape2d.Shape2D;
import com.github.tacchang001.fastgeom3d.shape3d.Shape3D;
import com.github.tacchang001.fastgeom3d.trajectory.BallisticTrajectory;

/**
 * 幾何判定の共通API。3DはXYZ、2DはXYへの水平投影で判定する。
 */
public interface GeometryQuery {
    /**
     * 3D弾道と図形の最初の交差を求める。
     *
     * @param trajectory 判定する弾道
     * @param target 交差対象の3D図形
     * @param tolerance 座標比較の許容誤差
     * @return HitまたはMiss
     */
    IntersectionResult intersect(BallisticTrajectory trajectory, Shape3D target, Tolerance tolerance);

    /**
     * 3D弾道の終点が図形内・境界・外か判定する。
     *
     * @param trajectory 判定する弾道
     * @param target 包含対象の3D図形
     * @param tolerance 座標比較の許容誤差
     * @return 包含状態
     */
    Containment containsEndpoint(BallisticTrajectory trajectory, Shape3D target, Tolerance tolerance);

    /**
     * Zを無視したXY投影で、2D弾道と図形の最初の交差を求める。
     *
     * @param trajectory 判定する弾道
     * @param target 交差対象の2D図形
     * @param tolerance XY座標比較の許容誤差
     * @return HitまたはMiss
     */
    IntersectionResult intersect2D(BallisticTrajectory trajectory, Shape2D target, Tolerance tolerance);

    /**
     * Zを無視したXY投影で、弾道終点の包含状態を判定する。
     *
     * @param trajectory 判定する弾道
     * @param target 包含対象の2D図形
     * @param tolerance XY座標比較の許容誤差
     * @return 包含状態
     */
    Containment containsEndpoint2D(BallisticTrajectory trajectory, Shape2D target, Tolerance tolerance);
}
