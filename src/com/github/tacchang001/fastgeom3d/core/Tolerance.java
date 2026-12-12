package com.github.tacchang001.fastgeom3d.core;

/** 計算精度の基準（実用精度向け：デフォルト 1e-6 m = 1マイクロメートル） */
public record Tolerance(double epsilon) {
    public static final Tolerance DEFAULT = new Tolerance(1e-6);

    public Tolerance {
        if (!(epsilon > 0.0) || Double.isNaN(epsilon)) {
            throw new IllegalArgumentException("epsilon must be positive");
        }
    }

    public boolean isZero(double value) {
        return Math.abs(value) <= epsilon;
    }
}
