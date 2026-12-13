package com.github.tacchang001.fastgeom3d.query;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import java.util.Optional;

/**
 * 交差判定結果。Hitは最初に触れた区間とentry、貫通時のexitを保持する。
 */
public sealed interface IntersectionResult
    permits IntersectionResult.Hit, IntersectionResult.Miss {

    /**
     * 最初の交差を表す。exitPointは線分が図形を貫通した場合だけ存在する。
     *
     * @param segmentIndex 最初に交差した区間番号
     * @param t 区間内の正規化パラメータ
     * @param entryPoint 最初の交点
     * @param exitPoint 貫通時の離脱点
     */
    record Hit(
        int segmentIndex,           // 折れ線の何番目の区間で最初に交差したか
        double t,                   // その区間内の正規化パラメータ [0.0, 1.0]
        Point3D entryPoint,         // 最初の交点。2DではZを無視したXYから復元する
        Optional<Point3D> exitPoint // 線分が図形を貫通した場合だけ離脱点を持つ
    ) implements IntersectionResult {}

    /** 交差がないことを表す。 */
    record Miss() implements IntersectionResult {}

    /**
     * この結果がHitか判定する。
     *
     * @return Hitならtrue
     */
    default boolean isHit() {
        // sealed階層を使うため、HitかMissかを型判定で単純に区別できる。
        return this instanceof Hit;
    }
}