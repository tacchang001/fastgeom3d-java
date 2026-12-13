package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 回転した楕円。semiMajor/semiMinorはメートル、rotationRadはラジアン。
 * 判定では中心を原点にし、回転と軸長で単位楕円へ正規化する。
 *
 * @param center 中心座標
 * @param semiMajor 長軸半径
 * @param semiMinor 短軸半径
 * @param rotationRad 回転角（ラジアン）
 */
public record Ellipse2D(Point2D center, double semiMajor, double semiMinor, double rotationRad) implements Shape2D {}