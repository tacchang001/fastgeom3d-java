package com.github.tacchang001.fastgeom3d.query;

/**
 * 終点の包含結果。許容誤差内の境界はON_BOUNDARYとして明示する。
 */
public enum Containment {
    /** 図形の内部。 */
    INSIDE,
    /** 許容誤差内の図形境界。 */
    ON_BOUNDARY,
    /** 図形の外。 */
    OUTSIDE;

    /**
     * 内部または境界のいずれかか判定する。
     *
     * @return 内部または境界ならtrue
     */
    public boolean isInsideOrBoundary() {
        // 交差判定では内部と境界の両方を「図形に触れている」とみなす。
        return this == INSIDE || this == ON_BOUNDARY;
    }
}