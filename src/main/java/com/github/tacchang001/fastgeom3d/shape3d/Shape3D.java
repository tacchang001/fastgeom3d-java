package com.github.tacchang001.fastgeom3d.shape3d;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.shape2d.Shape2D;

/**
 * 3D図形の閉じた階層。Zは高さメートル、XYは局所平面座標として扱う。
 */
public sealed interface Shape3D permits Hemisphere3D, Prism3D, Sphere3D {
}
