package com.github.tacchang001.fastgeom3d.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tacchang001.fastgeom3d.query.Containment;
import com.github.tacchang001.fastgeom3d.query.IntersectionResult;
import com.github.tacchang001.fastgeom3d.trajectory.BallisticTrajectory;
import com.github.tacchang001.fastgeom3d.trajectory.RangePolicy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** コア演算、許容誤差、弾道点列、50km範囲政策の不変条件を確認する。 */
class CoreAndTrajectoryTest {

    /**
     * 2D/3Dの加減算・内積・外積・距離と線分補間を確認する。
     */
    @Test
    void corePointAndSegmentOperationsCoverTrueAndFalseBranches() {
        // 2D/3Dの加減算・内積・外積・距離と、線分t補間を確認する。
        Point2D p2 = new Point2D(3.0, 4.0);
        assertEquals(new Point2D(5.0, 6.0), p2.add(new Point2D(2.0, 2.0)));
        assertEquals(new Point2D(1.0, 2.0), p2.subtract(new Point2D(2.0, 2.0)));
        assertEquals(new Point2D(7.0, 8.0), p2.addScaled(new Point2D(2.0, 2.0), 2.0));
        assertEquals(22.0, p2.dot(new Point2D(2.0, 4.0)));
        assertEquals(4.0, p2.cross(new Point2D(2.0, 4.0)));
        assertEquals(25.0, p2.lengthSquared());
        assertEquals(5.0, p2.length());
        assertEquals(5.0, p2.distanceTo(new Point2D(0.0, 0.0)));
        assertEquals(25.0, p2.distanceSquaredTo(new Point2D(0.0, 0.0)));

        Point3D p3 = new Point3D(1.0, 2.0, 3.0);
        assertEquals(new Point2D(1.0, 2.0), p3.xy());
        assertEquals(new Point3D(2.0, 4.0, 6.0), p3.add(p3));
        assertEquals(new Point3D(0.0, 0.0, 0.0), p3.subtract(p3));
        assertEquals(new Point3D(2.0, 4.0, 6.0), p3.addScaled(p3, 1.0));
        assertEquals(14.0, p3.dot(p3));
        assertEquals(14.0, p3.lengthSquared());
        assertEquals(Math.sqrt(14.0), p3.distanceTo(new Point3D(0.0, 0.0, 0.0)));

        Segment3D segment = new Segment3D(p3, new Point3D(3.0, 6.0, 3.0));
        assertEquals(new Point3D(2.0, 4.0, 0.0), segment.delta());
        assertEquals(new Point3D(2.0, 4.0, 3.0), segment.at(0.5));
        assertEquals(Math.hypot(2.0, 4.0), segment.horizontalLength());
    }

    /**
     * 許容誤差の内外と、不正なepsilonを確認する。
     */
    @Test
    void toleranceBranchesCoverPositiveAndNegativeComparisons() {
        // 許容誤差の内外と、0・負・NaNという不正なepsilonを確認する。
        Tolerance tolerance = new Tolerance(0.01);
        assertTrue(tolerance.isZero(0.009));
        assertFalse(tolerance.isZero(0.011));
        assertTrue(tolerance.le(1.0, 1.009));
        assertFalse(tolerance.le(1.0, 0.989));
        assertTrue(tolerance.ge(1.0, 0.991));
        assertFalse(tolerance.ge(1.0, 1.011));
        assertThrows(IllegalArgumentException.class, () -> new Tolerance(0.0));
        assertThrows(IllegalArgumentException.class, () -> new Tolerance(-1.0));
        assertThrows(IllegalArgumentException.class, () -> new Tolerance(Double.NaN));
    }

    /**
     * 点列不足、null方針、外部リスト変更による不変性を確認する。
     */
    @Test
    void trajectoryRejectsInvalidPointsAndNullPolicy() {
        // 点列不足、null政策、外部リスト変更による不変性を確認する。
        assertThrows(IllegalArgumentException.class,
            () -> new BallisticTrajectory(null, new RangePolicy.FlatPlane50Km()));
        assertThrows(IllegalArgumentException.class,
            () -> new BallisticTrajectory(List.of(new Point3D(0, 0, 0)),
                new RangePolicy.FlatPlane50Km()));
        assertThrows(IllegalArgumentException.class,
            () -> new BallisticTrajectory(
                List.of(new Point3D(0, 0, 0), new Point3D(1, 0, 0)), null));

        ArrayList<Point3D> mutable = new ArrayList<>();
        mutable.add(new Point3D(0, 0, 0));
        mutable.add(new Point3D(1, 0, 0));
        BallisticTrajectory trajectory = new BallisticTrajectory(
            mutable, new RangePolicy.FlatPlane50Km());
        mutable.add(new Point3D(2, 0, 0));
        assertEquals(2, trajectory.points().size());
        assertEquals(new Point3D(0, 0, 0), trajectory.start());
        assertEquals(new Point3D(1, 0, 0), trajectory.end());
        assertEquals(1, trajectory.segments().size());
    }

    /**
     * 50kmちょうどを許容し、超過と不正な上限を拒否する。
     */
    @Test
    void flatPlanePolicyAccepts50KmAndRejectsOverLimit() {
        // 50kmちょうどは許容し、超過・不正な上限を拒否する。
        RangePolicy.FlatPlane50Km policy = new RangePolicy.FlatPlane50Km();
        policy.validate(50_000.0);
        assertThrows(IllegalArgumentException.class, () -> policy.validate(50_000.0001));
        assertThrows(IllegalArgumentException.class, () -> new RangePolicy.FlatPlane50Km(0.0));
        assertThrows(IllegalArgumentException.class, () -> new RangePolicy.FlatPlane50Km(-1.0));
        assertThrows(IllegalArgumentException.class,
            () -> new RangePolicy.FlatPlane50Km(Double.NaN));

        BallisticTrajectory exactly50Km = new BallisticTrajectory(
            List.of(new Point3D(0, 0, 0), new Point3D(30_000, 0, 0),
                new Point3D(50_000, 0, 0)),
            policy);
        assertEquals(50_000.0, exactly50Km.segments().get(0).horizontalLength()
            + exactly50Km.segments().get(1).horizontalLength());
        assertThrows(IllegalArgumentException.class,
            () -> new BallisticTrajectory(
                List.of(new Point3D(0, 0, 0), new Point3D(50_000.0001, 0, 0)),
                policy));
    }

    /**
     * 3状態の包含判定ヘルパーとHit/Missの型判定を確認する。
     */
    @Test
    void containmentAndIntersectionResultsExposeTheirBranches() {
        // 3状態の境界判定ヘルパーと、Hit/Missの型判定を確認する。
        assertTrue(Containment.INSIDE.isInsideOrBoundary());
        assertTrue(Containment.ON_BOUNDARY.isInsideOrBoundary());
        assertFalse(Containment.OUTSIDE.isInsideOrBoundary());

        IntersectionResult.Hit hit = new IntersectionResult.Hit(
            0, 0.5, new Point3D(0, 0, 0), java.util.Optional.empty());
        assertTrue(hit.isHit());
        assertFalse(new IntersectionResult.Miss().isHit());
    }
}
