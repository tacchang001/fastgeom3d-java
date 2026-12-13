package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;
import java.util.List;

/**
 * XY平面図形の閉じた階層。実装を限定し、switchの網羅性を保つ。
 * 座標はメートル、角度はラジアンを前提とする。
 */
public sealed interface Shape2D
    permits PointShape2D, LineShape2D, Rectangle2D, Polygon2D, Circle2D, Ellipse2D, Sector2D {
}
