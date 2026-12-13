package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 半径0の点図形。許容誤差以内なら境界上とみなす。
 *
 * @param point 点の座標
 */
public record PointShape2D(Point2D point) implements Shape2D {}