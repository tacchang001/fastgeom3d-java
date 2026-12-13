package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;
import java.util.List;

/**
 * 頂点列で表す多角形。辺は隣接頂点を結び、最後と最初も閉じる。
 *
 * @param vertices 頂点列
 */
public record Polygon2D(List<Point2D> vertices) implements Shape2D {}