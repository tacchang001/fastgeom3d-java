package com.github.tacchang001.fastgeom3d.shape2d;

import com.github.tacchang001.fastgeom3d.core.Point2D;

/**
 * 円扇形。角度はラジアン、sweepAngleRadの符号で回転方向を表す。
 * startAngleRad + sweepAngleRadまでを角度ラップアラウンド込みで判定する。
 *
 * @param center 中心座標
 * @param radius 半径
 * @param startAngleRad 開始角（ラジアン）
 * @param sweepAngleRad 扇形の角度幅（ラジアン）
 */
public record Sector2D(Point2D center, double radius, double startAngleRad, double sweepAngleRad) implements Shape2D {}