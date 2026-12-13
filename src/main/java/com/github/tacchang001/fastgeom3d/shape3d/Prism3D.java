package com.github.tacchang001.fastgeom3d.shape3d;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.shape2d.Shape2D;

/**
 * 2D底面をZ方向に押し出したプリズム。minZ/maxZは上下端面の高さ。
 *
 * @param base XY平面の底面図形
 * @param minZ 下端面の高さ
 * @param maxZ 上端面の高さ
 */
public record Prism3D(Shape2D base, double minZ, double maxZ) implements Shape3D {
    /**
     * 底面と高さ範囲を検証する。
     *
     * @throws IllegalArgumentException 底面がnull、または高さ範囲が不正の場合
     */
    public Prism3D {
        // 底面なしではXY判定を行えないため拒否する。
        if (base == null) {
            throw new IllegalArgumentException("base shape must not be null");
        }
        // 上下が逆転した範囲やNaNは無効な高さとして拒否する。
        if (Double.isNaN(minZ) || Double.isNaN(maxZ) || minZ > maxZ) {
            throw new IllegalArgumentException("invalid Z range: [" + minZ + ", " + maxZ + "]");
        }
    }
}