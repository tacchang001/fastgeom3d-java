package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 円。半径はメートル、境界は中心からの距離が半径に等しい点。
 *
 * @param center 中心座標
 * @param radius 半径
 */
public record Circle2D(Point2D center, double radius) implements Shape2D {}