package com.github.tacchang001.fastgeom3d.query;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.github.tacchang001.fastgeom3d.core.Point2D;
import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Tolerance;
import com.github.tacchang001.fastgeom3d.shape2d.Rectangle2D;
import com.github.tacchang001.fastgeom3d.shape3d.Hemisphere3D;
import com.github.tacchang001.fastgeom3d.shape3d.Prism3D;
import com.github.tacchang001.fastgeom3d.shape3d.Sphere3D;
import com.github.tacchang001.fastgeom3d.trajectory.BallisticTrajectory;
import java.util.List;
import org.junit.jupiter.api.Test;

/** 3D図形の交差・終点包含と、Z/法線/上下端面の境界条件を確認する。 */
class Geometry3DTest {

    private final DefaultGeometryQuery query = new DefaultGeometryQuery();
    private final Tolerance tolerance = new Tolerance(1e-6);

    /**
     * 球の貫通、Miss、縮退線分、Tolerance境界、3状態の包含を確認する。
     */
    @Test
    void sphereIntersectionAndContainmentCoverHitMissDegenerateAndTolerance() {
        // 球の貫通、Miss、縮退線分、Tolerance境界、3状態の包含を確認する。
        Sphere3D sphere = new Sphere3D(new Point3D(0, 0, 0), 1.0);
        IntersectionResult.Hit hit = assertHit(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 0), new Point3D(2, 0, 0)),
            sphere, tolerance));
        assertEquals(0.25, hit.t(), 1e-6);
        assertPoint(hit.entryPoint(), -1.0, 0.0, 0.0);
        assertTrue(hit.exitPoint().isPresent());

        assertFalse(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(-2, 2, 0), new Point3D(2, 2, 0)),
            sphere, tolerance).isHit());
        assertHit(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(0, 0, 0), new Point3D(0, 0, 0)),
            sphere, tolerance));

        Tolerance eps = new Tolerance(0.01);
        assertHit(query.intersect(
            BallisticTrajectory.ofSegment(
                new Point3D(1.005, 0, 0), new Point3D(1.005, 0, 0)),
            sphere, eps));

        assertEquals(Containment.INSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 0)), sphere, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(1, 0, 0)), sphere, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint(
            trajectory(new Point3D(2, 0, 0)), sphere, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(1.005, 0, 0)), sphere, eps));
    }

    /**
     * XY底面とZ範囲の共通部分、および上下端面の境界を確認する。
     */
    @Test
    void prismUsesXYBaseAndZBoundsIncludingFaces() {
        // XY底面とZ範囲の共通部分、および上下端面の境界を確認する。
        Prism3D prism = new Prism3D(new Rectangle2D(
            new Point2D(-1, -1), new Point2D(1, 1)), 0.0, 10.0);
        IntersectionResult.Hit hit = assertHit(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(-2, 0, 5), new Point3D(2, 0, 5)),
            prism, tolerance));
        assertEquals(0.25, hit.t(), 1e-9);
        assertTrue(hit.exitPoint().isPresent());

        IntersectionResult.Hit zHit = assertHit(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(0, 0, -5), new Point3D(0, 0, 15)),
            prism, tolerance));
        assertEquals(0.25, zHit.t(), 1e-9);
        assertEquals(0.75, zHit.exitPoint().isPresent()
            ? zHit.exitPoint().orElseThrow().z() / 20.0 + 0.25 : -1.0, 1e-9);

        assertFalse(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(2, 0, 5), new Point3D(3, 0, 5)),
            prism, tolerance).isHit());

        assertEquals(Containment.INSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 5)), prism, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(1, 0, 5)), prism, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 10)), prism, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 11)), prism, tolerance));
    }

    /**
     * 法線方向の内側、底面、ドーム境界、反転法線を確認する。
     */
    @Test
    void hemisphereUsesNormalDirectionAndBasePlane() {
        // 法線方向の内側、底面、ドーム境界、反転法線を確認する。
        Hemisphere3D up = new Hemisphere3D(
            new Point3D(0, 0, 0), 1.0, 0.0, 0.0, 1.0);
        assertEquals(Containment.INSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 0.5)), up, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 0)), up, tolerance));
        assertEquals(Containment.ON_BOUNDARY, query.containsEndpoint(
            trajectory(new Point3D(0, 0, 1)), up, tolerance));
        assertEquals(Containment.OUTSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, -0.5)), up, tolerance));

        IntersectionResult.Hit hit = assertHit(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(0, 0, -2), new Point3D(0, 0, 2)),
            up, tolerance));
        assertEquals(0.5, hit.t(), 1e-6);
        assertPoint(hit.entryPoint(), 0.0, 0.0, 0.0);
        assertTrue(hit.exitPoint().isPresent());

        assertFalse(query.intersect(
            BallisticTrajectory.ofSegment(new Point3D(0, 0, -2), new Point3D(0, 0, -1)),
            up, tolerance).isHit());

        Hemisphere3D down = new Hemisphere3D(
            new Point3D(0, 0, 0), 1.0, 0.0, 0.0, -1.0);
        assertEquals(Containment.INSIDE, query.containsEndpoint(
            trajectory(new Point3D(0, 0, -0.5)), down, tolerance));
    }

    /**
     * 2区間目でのヒットと、半径・法線の不正入力を確認する。
     */
    @Test
    void thirdDSecondSegmentAndInvalidHemisphereInput() {
        // 2区間目でのヒットと、半径・法線の不正入力を確認する。
        Sphere3D sphere = new Sphere3D(new Point3D(0, 0, 0), 1.0);
        BallisticTrajectory twoSegments = new BallisticTrajectory(List.of(
            new Point3D(-2, 2, 0), new Point3D(0, 2, 0), new Point3D(0, 0, 0)),
            new com.github.tacchang001.fastgeom3d.trajectory.RangePolicy.FlatPlane50Km());
        assertEquals(1, assertHit(query.intersect(twoSegments, sphere, tolerance)).segmentIndex());

        assertThrows(IllegalArgumentException.class,
            () -> new Hemisphere3D(new Point3D(0, 0, 0), 0.0, 0, 0, 1));
        assertThrows(IllegalArgumentException.class,
            () -> new Hemisphere3D(new Point3D(0, 0, 0), 1.0, 0, 0, 0));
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

    /**
     * 3D点の各成分を許容誤差付きで比較する。
     *
     * @param point 実際の点
     * @param x 期待するX座標
     * @param y 期待するY座標
     * @param z 期待するZ座標
     */
    private void assertPoint(Point3D point, double x, double y, double z) {
        assertEquals(x, point.x(), 1e-6);
        assertEquals(y, point.y(), 1e-6);
        assertEquals(z, point.z(), 1e-6);
    }
}
