package com.github.tacchang001.fastgeom3d.trajectory;

import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Segment3D;
import java.util.List;

/** 50km以内（平面近似）と50km以上（将来拡張）の境界を明示するポリシー */
public sealed interface RangePolicy permits RangePolicy.FlatPlane50Km {
    double MAX_FLAT_RANGE_METERS = 50_000.0;

    record FlatPlane50Km() implements RangePolicy {
        public void validate(double horizontalRangeMeters) {
            if (horizontalRangeMeters > MAX_FLAT_RANGE_METERS) {
                throw new UnsupportedOperationException(
                    "Range exceeds 50km flat-plane limit: " + horizontalRangeMeters + "m"
                );
            }
        }
    }
}
