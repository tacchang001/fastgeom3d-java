package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 軸平行の矩形。minとmaxは各軸で小・大の座標を表す。
 *
 * @param min 最小座標
 * @param max 最大座標
 */
public record Rectangle2D(Point2D min, Point2D max) implements Shape2D {}