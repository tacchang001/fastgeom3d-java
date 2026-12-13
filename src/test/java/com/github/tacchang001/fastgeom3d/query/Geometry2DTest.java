package com.github.tacchang001.fastgeom3d.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tacchang001.fastgeom3d.core.Point2D;
import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Tolerance;
import com.github.tacchang001.fastgeom3d.shape2d.Circle2D;
import com.github.tacchang001.fastgeom3d.shape2d.Ellipse2D;
import com.github.tacchang001.fastgeom3d.shape2d.LineShape2D;
import com.github.tacchang001.fastgeom3d.shape2d.PointShape2D;
import com.github.tacchang001.fastgeom3d.shape2d.Polygon2D;
import com.github.tacchang001.fastgeom3d.shape2d.Rectangle2D;
import com.github.tacchang001.fastgeom3d.shape2d.Sector2D;
import com.github.tacchang001.fastgeom3d.trajectory.BallisticTrajectory;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Zを無視した2D水平投影の包含・交差と各図形の境界条件を確認する。 */
class Geometry2DTest {

    private final DefaultGeometryQuery query = new DefaultGeometryQuery();
    private final Tolerance tolerance = new Tolerance(1e-6);

    /**
     * 全7図形でINSIDE/ON_BOUNDARY/OUTSIDEを確認し、非凸Polygonも扱う。
     */
    @Test
    void containsEndpoint2DForAllShapeTypes() {
        // 全7図形でINSIDE/ON_BOUNDARY/OUTSIDEを確認し、非凸Polygonも扱う。
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(0, 0, 99)), new PointShape2D(new Point2D(0, 0)), tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(0, 0, 99)), new LineShape2D(
                new Point2D(-1, 0), new Point2D(1, 0)), tolerance));
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(0, 0, 99)), new Rectangle2D(
                new Point2D(-1, -1), new Point2D(1, 1)), tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(1, 0, 99)), new Rectangle2D(
                new Point2D(-1, -1), new Point2D(1, 1)), tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(2, 0, 99)), new Rectangle2D(
                new Point2D(-1, -1), new Point2D(1, 1)), tolerance));

        Polygon2D concave = new Polygon2D(List.of(
            new Point2D(-2, -2), new Point2D(2, -2), new Point2D(0, 0),
            new Point2D(2, 2), new Point2D(-2, 2)));
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(1, -1.5, 0)), concave, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(0, -2, 0)), concave, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(3, 0, 0)), concave, tolerance));

        Circle2D circle = new Circle2D(new Point2D(0, 0), 1.0);
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(0, 0, 0)), circle, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(1, 0, 0)), circle, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(2, 0, 0)), circle, tolerance));

        Ellipse2D ellipse = new Ellipse2D(new Point2D(0, 0), 2.0, 1.0, 0.0);
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(0, 0, 0)), ellipse, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(2, 0, 0)), ellipse, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(3, 0, 0)), ellipse, tolerance));

        Sector2D sector = new Sector2D(new Point2D(0, 0), 2.0,
            Math.toRadians(350.0), Math.toRadians(40.0));
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(1, 0, 0)), sector, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(2, 0, 0)), sector, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(-1, 0, 0)), sector, tolerance));
    }

    /**
     * Toleranceの境界内・外で境界扱いが切り替わることを確認する。
     */
    @Test
    void toleranceBoundaryIsOnBoundaryInsideAndOutside() {
        // Toleranceの境界内・外で、境界扱いが切り替わることを確認する。
        Tolerance eps = new Tolerance(0.01);
        Circle2D circle = new Circle2D(new Point2D(0, 0), 1.0);
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint2D(
            trajectory(new Point3D(1.005, 0, 0)), circle, eps));
        assertEquals(Containment.INSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(0.98, 0, 0)), circle, eps));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint2D(
            trajectory(new Point3D(1.02, 0, 0)), circle, eps));
    }

    /**
     * 貫通、entryのみ、Miss、2区間目でのヒットを確認する。
     */
    @Test
    void intersect2DReturnsEntryOnlyThroughMissAndSecondSegment() {
        // 貫通、entryのみ、Miss、2区間目でのヒットを確認する。
        Circle2D circle = new Circle2D(new Point2D(0, 0), 1.0);
        IntersectionResult through = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(2, 0, 0)),
            circle, tolerance);
        IntersectionResult.Hit throughHit = assertHit(through);
        assertEquals(0, throughHit.segmentIndex());
        assertEquals(0.25, throughHit.t(), 1e-9);
        assertEquals(new Point3D(-1, 0, 0), throughHit.entryPoint());
        assertTrue(throughHit.exitPoint().isPresent());
        assertEquals(new Point3D(1, 0, 0), throughHit.exitPoint().orElseThrow());

        IntersectionResult entryOnly = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(-1, 0, 0)),
            circle, tolerance);
        IntersectionResult.Hit entryHit = assertHit(entryOnly);
        assertEquals(1.0, entryHit.t(), 1e-9);
        assertFalse(entryHit.exitPoint().isPresent());

        IntersectionResult miss = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 2, 0), new Point3D(2, 2, 0)),
            circle, tolerance);
        assertFalse(miss.isHit());

        BallisticTrajectory twoSegments = new BallisticTrajectory(List.of(
            new Point3D(-2, 2, 0), new Point3D(0, 2, 0), new Point3D(0, 0, 0)),
            new com.github.tacchang001.fastgeom3d.trajectory.RangePolicy.FlatPlane50Km());
        IntersectionResult second = query.intersect2D(twoSegments, circle, tolerance);
        assertEquals(1, assertHit(second).segmentIndex());
    }

    /**
     * 始点=終点の縮退線分と許容誤差境界の交差を確認する。
     */
    @Test
    void intersect2DHandlesDegenerateAndToleranceBoundary() {
        // 始点=終点の縮退線分と、許容誤差境界の交差を確認する。
        Circle2D circle = new Circle2D(new Point2D(0, 0), 1.0);
        IntersectionResult degenerate = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(0, 0, 0), new Point3D(0, 0, 0)),
            circle, tolerance);
        assertHit(degenerate);

        Tolerance eps = new Tolerance(0.01);
        IntersectionResult nearBoundary = query.intersect2D(
            BallisticTrajectory.ofSegment(
                new Point3D(1.005, 0, 0), new Point3D(1.005, 0, 0)),
            circle, eps);
        assertHit(nearBoundary);
    }

    /**
     * 2D図形のswitch分岐と各図形固有の交点計算を確認する。
     */
    @Test
    void intersect2DForPointLineRectanglePolygonEllipseAndSector() {
        // 2D図形のswitch分岐と、各図形固有の交点計算を確認する。
        assertEquals(0.5, assertHit(query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-1, 0, 0), new Point3D(1, 0, 0)),
            new PointShape2D(new Point2D(0, 0)), tolerance)).t(), 1e-9);

        IntersectionResult lineHit = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(2, 0, 0)),
            new LineShape2D(new Point2D(-1, 0), new Point2D(1, 0)), tolerance);
        assertEquals(0.25, assertHit(lineHit).t(), 1e-9);

        Rectangle2D rectangle = new Rectangle2D(
            new Point2D(-1, -1), new Point2D(1, 1));
        IntersectionResult rectangleHit = query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(2, 0, 0)),
            rectangle, tolerance);
        assertEquals(0.25, assertHit(rectangleHit).t(), 1e-9);

        Polygon2D polygon = new Polygon2D(List.of(
            new Point2D(-2, -2), new Point2D(2, -2), new Point2D(0, 0),
            new Point2D(2, 2), new Point2D(-2, 2)));
        assertTrue(query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-3, 0, 0), new Point3D(3, 0, 0)),
            polygon, tolerance).isHit());

        Ellipse2D ellipse = new Ellipse2D(new Point2D(0, 0), 2.0, 1.0, 0.0);
        assertEquals(1.0 / 6.0, assertHit(query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-3, 0, 0), new Point3D(3, 0, 0)),
            ellipse, tolerance)).t(), 1e-9);

        Sector2D sector = new Sector2D(new Point2D(0, 0), 2.0,
            Math.toRadians(350.0), Math.toRadians(40.0));
        assertTrue(query.intersect2D(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(2, 0, 0)),
            sector, tolerance).isHit());
    }

    /**
     * 既定の始点から指定終点までの単一線分弾道を作る。
     *
     * @param end 終点
     * @return 単一線分弾道
     */
    private BallisticTrajectory trajectory(Point3D end) {
        return BallisticTrajectory.ofSegment(new Point3D(-10, 0, 0), end);
    }

    /**
     * 結果がHitであることを確認して返す。
     *
     * @param result 判定結果
     * @return Hit結果
     */
    private IntersectionResult.Hit assertHit(IntersectionResult result) {
        assertTrue(result instanceof IntersectionResult.Hit);
        return (IntersectionResult.Hit) result;
    }
}
