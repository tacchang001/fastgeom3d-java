package com.github.tacchang001.fastgeom3d.shape3d;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.shape2d.Shape2D;

/**
 * 中心と半径で表す球。半径はメートル単位。
 *
 * @param center 中心座標
 * @param radius 半径
 */
public record Sphere3D(Point3D center, double radius) implements Shape3D {
    /**
     * 正の有限半径を検証する。
     *
     * @throws IllegalArgumentException 半径が0以下またはNaNの場合
     */
    public Sphere3D {
        // 半径0以下やNaNは球の境界を定義できないため拒否する。
        if (!(radius > 0.0) || Double.isNaN(radius)) {
            throw new IllegalArgumentException("radius must be positive");
        }
    }
}