package com.github.tacchang001.fastgeom3d.shape3d;

import com.github.tacchang001.fastgeom3d.core.Point3D;

/**
 * 法線方向の球面ドーム。法線の向きが「内側」を定義し、底面も含む。
 *
 * @param center 球の中心
 * @param radius 球の半径
 * @param normalX 法線X成分
 * @param normalY 法線Y成分
 * @param normalZ 法線Z成分
 */
public record Hemisphere3D(Point3D center, double radius, double normalX, double normalY, double normalZ) implements Shape3D {
    /**
     * 半径と法線ベクトルを検証する。
     *
     * @throws IllegalArgumentException 半径が不正、または法線が零ベクトルの場合
     */
    public Hemisphere3D {
        // 半径は球と同様に正値のみ受け付ける。
        if (!(radius > 0.0) || Double.isNaN(radius)) {
            throw new IllegalArgumentException("radius must be positive");
        }
        double normalLengthSquared =
            normalX * normalX + normalY * normalY + normalZ * normalZ;
        // 零ベクトルは内側を決められないため拒否する。
        if (!(normalLengthSquared > 0.0) || !Double.isFinite(normalLengthSquared)) {
            throw new IllegalArgumentException("normal must be non-zero");
        }
    }
}