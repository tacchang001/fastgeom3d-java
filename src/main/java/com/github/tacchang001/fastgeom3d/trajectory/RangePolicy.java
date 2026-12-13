package com.github.tacchang001.fastgeom3d.trajectory;

/**
 * 弾道座標の有効範囲を定義する方針。地球曲率を扱わない平面近似を分離する。
 */
public sealed interface RangePolicy permits RangePolicy.FlatPlane50Km {
    /**
     * 設定された最大水平距離を返す。
     *
     * @return 最大水平距離
     */
    double maxRangeMeters();

    /**
     * 50km以内の平面座標を使う範囲方針。
     *
     * @param maxRangeMeters 許容する最大水平距離
     */
    record FlatPlane50Km(double maxRangeMeters) implements RangePolicy {
        /**
         * 上限値を検証する。
         *
         * @throws IllegalArgumentException 上限が0以下またはNaNの場合
         */
        public FlatPlane50Km {
            // 上限は正値のみ。NaNを除外して範囲比較が常に決定的になるようにする。
            if (!(maxRangeMeters > 0.0) || Double.isNaN(maxRangeMeters)) {
                throw new IllegalArgumentException("maxRangeMeters must be positive");
            }
        }

        /**
         * 50kmを上限とする標準方針を作る。
         */
        public FlatPlane50Km() {
            this(50_000.0);
        }

        /**
         * 水平距離が上限以内か検証する。ちょうど上限は許容する。
         *
         * @param horizontalDistanceMeters 検証する水平距離
         * @throws IllegalArgumentException 上限を超える場合
         */
        public void validate(double horizontalDistanceMeters) {
            // 境界値ちょうどは許容し、上限を超える場合だけ拒否する。
            if (horizontalDistanceMeters > maxRangeMeters) {
                throw new IllegalArgumentException(
                    "Horizontal distance " + horizontalDistanceMeters + "m exceeds limit (" + maxRangeMeters + "m)"
                );
            }
        }
    }
}