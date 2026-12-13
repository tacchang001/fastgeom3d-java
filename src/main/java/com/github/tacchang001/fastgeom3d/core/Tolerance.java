package com.github.tacchang001.fastgeom3d.core;

/**
 * 幾何判定の許容誤差。座標値と同じメートル単位で比較する。
 *
 * @param epsilon 許容誤差
 */
public record Tolerance(double epsilon) {
    public static final Tolerance DEFAULT = new Tolerance(1e-6);

    /**
     * 許容誤差が正の有限値か検証する。
     *
     * @throws IllegalArgumentException epsilonが0以下またはNaNの場合
     */
    public Tolerance {
        // 0以下やNaNは境界判定を不安定にするため拒否する。
        if (!(epsilon > 0.0) || Double.isNaN(epsilon)) {
            throw new IllegalArgumentException("epsilon must be positive");
        }
    }

    /**
     * 値が許容誤差以内でゼロとみなせるか判定する。
     *
     * @param value 判定する値
     * @return 絶対値がepsilon以下ならtrue
     */
    public boolean isZero(double value) {
        return Math.abs(value) <= epsilon;
    }

    /**
     * aがb以下であるか、許容誤差内の超過ならtrueを返す。
     *
     * @param a 比較する値
     * @param b 基準値
     * @return 許容込みでa &lt;= bならtrue
     */
    public boolean le(double a, double b) {
        return a <= b + epsilon;
    }

    /**
     * aがb以上であるか、許容誤差内の不足ならtrueを返す。
     *
     * @param a 比較する値
     * @param b 基準値
     * @return 許容込みでa &gt;= bならtrue
     */
    public boolean ge(double a, double b) {
        return a >= b - epsilon;
    }
}
