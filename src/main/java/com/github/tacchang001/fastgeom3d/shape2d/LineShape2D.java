package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 有限線分図形。始点・終点を含むため、端点上も境界として扱う。
 *
 * @param start 線分の始点
 * @param end 線分の終点
 */
public record LineShape2D(Point2D start, Point2D end) implements Shape2D {}