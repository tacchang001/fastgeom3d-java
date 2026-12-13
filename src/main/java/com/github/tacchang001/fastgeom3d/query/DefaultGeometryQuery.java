package com.github.tacchang001.fastgeom3d.query;

import com.github.tacchang001.fastgeom3d.core.Point2D;
import com.github.tacchang001.fastgeom3d.core.Point3D;
import com.github.tacchang001.fastgeom3d.core.Segment3D;
import com.github.tacchang001.fastgeom3d.core.Tolerance;
import com.github.tacchang001.fastgeom3d.shape2d.Circle2D;
import com.github.tacchang001.fastgeom3d.shape2d.Ellipse2D;
import com.github.tacchang001.fastgeom3d.shape2d.LineShape2D;
import com.github.tacchang001.fastgeom3d.shape2d.PointShape2D;
import com.github.tacchang001.fastgeom3d.shape2d.Polygon2D;
import com.github.tacchang001.fastgeom3d.shape2d.Rectangle2D;
import com.github.tacchang001.fastgeom3d.shape2d.Sector2D;
import com.github.tacchang001.fastgeom3d.shape2d.Shape2D;
import com.github.tacchang001.fastgeom3d.shape3d.Hemisphere3D;
import com.github.tacchang001.fastgeom3d.shape3d.Prism3D;
import com.github.tacchang001.fastgeom3d.shape3d.Shape3D;
import com.github.tacchang001.fastgeom3d.shape3d.Sphere3D;
import com.github.tacchang001.fastgeom3d.trajectory.BallisticTrajectory;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * 50km以内の局所座標に対する幾何判定実装。
 * 2DはXY投影、3DはZを高さとして扱い、Toleranceはメートル単位で使用する。
 */
public final class DefaultGeometryQuery implements GeometryQuery {

    /**
     * 3D弾道と図形の最初の交差を求める。
     *
     * @param trajectory 判定する弾道
     * @param target 交差対象
     * @param tolerance 許容誤差
     * @return 最初のHit、またはMiss
     */
    @Override
    public IntersectionResult intersect(BallisticTrajectory trajectory, Shape3D target, Tolerance tolerance) {
        // 最初に交差した区間を返すため、区間番号の小さい順に評価する。
        List<Segment3D> segments = trajectory.segments();
        for (int i = 0; i < segments.size(); i++) {
            Segment3D segment = segments.get(i);
            Optional<double[]> range = switch (target) {
                case Prism3D prism -> intersectSegmentPrism(segment, prism, tolerance);
                case Sphere3D sphere -> intersectSegmentSphere(segment, sphere, tolerance);
                case Hemisphere3D hemi -> intersectSegmentHemisphere(segment, hemi, tolerance);
            };
            if (range.isPresent()) {
                return hit(i, segment, range.orElseThrow());
            }
        }
        return new IntersectionResult.Miss();
    }

    /**
     * 3D弾道の終点が図形内・境界・外か判定する。
     *
     * @param trajectory 判定する弾道
     * @param target 包含対象
     * @param tolerance 計算の許容誤差
     * @return 包含状態
     */
    @Override
    public Containment containsEndpoint(BallisticTrajectory trajectory, Shape3D target, Tolerance tolerance) {
        // 弾道の終点だけを判定し、始点や中間点は含めない。
        Point3D point = trajectory.end();
        return switch (target) {
            case Prism3D prism -> containsInPrism(point, prism, tolerance);
            case Sphere3D sphere -> containsInSphere(point, sphere, tolerance);
            case Hemisphere3D hemi -> containsInHemisphere(point, hemi, tolerance);
        };
    }

    /**
     * Zを無視したXY投影で、弾道と2D図形の最初の交差を求める。
     *
     * @param trajectory 判定する弾道
     * @param target 交差対象
     * @param tolerance XY座標の許容誤差
     * @return 最初のHit、またはMiss
     */
    @Override
    public IntersectionResult intersect2D(BallisticTrajectory trajectory, Shape2D target, Tolerance tolerance) {
        // 3D線分をXYに投影し、Zの違いを無視して平面交差を求める。
        List<Segment3D> segments = trajectory.segments();
        for (int i = 0; i < segments.size(); i++) {
            Segment3D segment = segments.get(i);
            Optional<double[]> range = intersectSegmentShape2D(segment, target, tolerance);
            if (range.isPresent()) {
                return hit(i, segment, range.orElseThrow());
            }
        }
        return new IntersectionResult.Miss();
    }

    /**
     * Zを無視したXY投影で、弾道終点の包含状態を判定する。
     *
     * @param trajectory 判定する弾道
     * @param target 包含対象
     * @param tolerance XY座標の許容誤差
     * @return 包含状態
     */
    @Override
    public Containment containsEndpoint2D(BallisticTrajectory trajectory, Shape2D target, Tolerance tolerance) {
        return contains2D(trajectory.end().xy(), target, tolerance);
    }

    /**
     * 交差範囲からHitを構築し、貫通時だけexitPointを設定する。
     *
     * @param index 区間番号
     * @param segment 対象線分
     * @param range 区間内のentry/exitパラメータ
     * @return Hit
     */
    private static IntersectionResult hit(int index, Segment3D segment, double[] range) {
        // range[0]/range[1]は区間内t。entryとexitがほぼ同一点ならentryのみを返す。
        double entryT = range[0];
        double exitT = range[1];
        Point3D entry = segment.at(entryT);
        Optional<Point3D> exit = exitT > entryT + 1e-9
            ? Optional.of(segment.at(exitT))
            : Optional.empty();
        return new IntersectionResult.Hit(index, entryT, entry, exit);
    }

    /**
     * プリズムのXY交差とZ範囲の共通部分を求める。
     *
     * @param segment 対象線分
     * @param prism 対象プリズム
     * @param tolerance 許容誤差
     * @return 共通するt範囲。交差なしなら空
     */
    private Optional<double[]> intersectSegmentPrism(Segment3D segment, Prism3D prism, Tolerance tolerance) {
        // プリズムは「XY底面との交差」と「Z高さ範囲」の共通部分として求める。
        Optional<double[]> zRange = zRange(segment, prism.minZ(), prism.maxZ(), tolerance);
        if (zRange.isEmpty()) {
            return Optional.empty();
        }
        Point2D start = segment.start().xy();
        Point2D end = segment.end().xy();
        if (start.equals(end)) {
            return contains2D(start, prism.base(), tolerance).isInsideOrBoundary()
                ? zRange : Optional.empty();
        }
        Optional<double[]> xyRange = intersectSegmentShape2D(segment, prism.base(), tolerance);
        if (xyRange.isEmpty()) {
            return Optional.empty();
        }
        return intersectRanges(xyRange.orElseThrow(), zRange.orElseThrow());
    }

    /**
     * 線分と球の交差範囲を二次方程式で求める。
     *
     * @param segment 対象線分
     * @param sphere 対象球
     * @param tolerance 半径の許容誤差
     * @return 線分内のt範囲。交差なしなら空
     */
    private Optional<double[]> intersectSegmentSphere(Segment3D segment, Sphere3D sphere, Tolerance tolerance) {
        // |start + t*d - center|^2 = r^2 の二次方程式を解く。
        Point3D f = segment.start().subtract(sphere.center());
        Point3D d = segment.delta();
        double a = d.lengthSquared();
        double r = sphere.radius() + tolerance.epsilon();
        if (a == 0.0) {
            // 縮退線分は始点が許容半径内にあるかだけを判定する。
            return f.lengthSquared() <= r * r
                ? Optional.of(new double[]{0.0, 0.0})
                : Optional.empty();
        }
        double b = 2.0 * f.dot(d);
        double c = f.lengthSquared() - r * r;
        double disc = b * b - 4.0 * a * c;
        if (disc < 0.0) {
            // 判別式が負なら線分と球面は交差しない。
            return Optional.empty();
        }
        double sqrtDisc = Math.sqrt(disc);
        double t1 = (-b - sqrtDisc) / (2.0 * a);
        double t2 = (-b + sqrtDisc) / (2.0 * a);
        double start = Math.max(0.0, Math.min(t1, t2));
        double end = Math.min(1.0, Math.max(t1, t2));
        return start <= end ? Optional.of(new double[]{start, end}) : Optional.empty();
    }

    /**
     * 球との交差範囲を法線の内側に絞り、半球との交差を求める。
     *
     * @param segment 対象線分
     * @param hemisphere 対象半球
     * @param tolerance 許容誤差
     * @return 線分内のt範囲。交差なしなら空
     */
    private Optional<double[]> intersectSegmentHemisphere(
        Segment3D segment, Hemisphere3D hemisphere, Tolerance tolerance
    ) {
        // まず球との交差範囲を求め、その後法線の内側だけに絞る。
        Optional<double[]> sphereRange = intersectSegmentSphere(
            segment,
            new Sphere3D(hemisphere.center(), hemisphere.radius()),
            tolerance
        );
        if (sphereRange.isEmpty()) {
            return Optional.empty();
        }
        Point3D normal = new Point3D(
            hemisphere.normalX(), hemisphere.normalY(), hemisphere.normalZ()
        );
        double normalLength = Math.sqrt(normal.lengthSquared());
        if (normalLength == 0.0) {
            // 零法線は内側を決められないため、図形不正としてMiss扱い。
            return Optional.empty();
        }
        Point3D n = normal.addScaled(normal, 1.0 / normalLength - 1.0);
        Point3D d = segment.delta();
        double c = n.dot(segment.start().subtract(hemisphere.center()));
        double slope = n.dot(d);
        double[] range = sphereRange.orElseThrow();
        if (Math.abs(slope) <= tolerance.epsilon()) {
            // 線分が底面に平行なら、始点が内側にある場合だけ全範囲を残す。
            return c >= -tolerance.epsilon() ? Optional.of(range) : Optional.empty();
        }
        double crossing = (-tolerance.epsilon() - c) / slope;
        if (slope > 0.0) {
            range[0] = Math.max(range[0], crossing);
        } else {
            range[1] = Math.min(range[1], crossing);
        }
        return range[0] <= range[1] ? Optional.of(range) : Optional.empty();
    }

    /**
     * 点がプリズム内・上下端面・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param prism 対象プリズム
     * @param tolerance 許容誤差
     * @return 包含状態
     */
    private Containment containsInPrism(Point3D point, Prism3D prism, Tolerance tolerance) {
        // Zが範囲外ならXYにかかわらずOUTSIDE。上下端面は境界として扱う。
        if (point.z() < prism.minZ() - tolerance.epsilon()
            || point.z() > prism.maxZ() + tolerance.epsilon()) {
            return Containment.OUTSIDE;
        }
        Containment xy = contains2D(point.xy(), prism.base(), tolerance);
        if (xy == Containment.OUTSIDE) {
            return Containment.OUTSIDE;
        }
        boolean zBoundary = Math.abs(point.z() - prism.minZ()) <= tolerance.epsilon()
            || Math.abs(point.z() - prism.maxZ()) <= tolerance.epsilon();
        return xy == Containment.ON_BOUNDARY || zBoundary
            ? Containment.ON_BOUNDARY
            : Containment.INSIDE;
    }

    /**
     * 点が球の内部・境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param sphere 対象球
     * @param tolerance 許容誤差
     * @return 包含状態
     */
    private Containment containsInSphere(Point3D point, Sphere3D sphere, Tolerance tolerance) {
        // 中心からの距離を半径と比較し、許容誤差内を境界とする。
        double distance = point.distanceTo(sphere.center());
        double eps = tolerance.epsilon();
        if (Math.abs(distance - sphere.radius()) <= eps) {
            return Containment.ON_BOUNDARY;
        }
        return distance < sphere.radius() ? Containment.INSIDE : Containment.OUTSIDE;
    }

    /**
     * 点が半球の内側・底面/球面境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param hemisphere 対象半球
     * @param tolerance 許容誤差
     * @return 包含状態
     */
    private Containment containsInHemisphere(
        Point3D point, Hemisphere3D hemisphere, Tolerance tolerance
    ) {
        // 球の包含判定を先に行い、法線の内側かを追加条件として確認する。
        Containment sphere = containsInSphere(
            point,
            new Sphere3D(hemisphere.center(), hemisphere.radius()),
            tolerance
        );
        if (sphere == Containment.OUTSIDE) {
            return Containment.OUTSIDE;
        }
        Point3D normal = new Point3D(
            hemisphere.normalX(), hemisphere.normalY(), hemisphere.normalZ()
        );
        double normalLength = Math.sqrt(normal.lengthSquared());
        if (normalLength == 0.0) {
            return Containment.OUTSIDE;
        }
        double dot = normal.dot(point.subtract(hemisphere.center())) / normalLength;
        if (dot < -tolerance.epsilon()) {
            // 法線と反対方向は半球の外側。
            return Containment.OUTSIDE;
        }
        if (sphere == Containment.ON_BOUNDARY || Math.abs(dot) <= tolerance.epsilon()) {
            // 球面境界または底面付近は境界として返す。
            return Containment.ON_BOUNDARY;
        }
        return Containment.INSIDE;
    }

    /**
     * 3D線分のXY投影を、2D図形の種類ごとに交差判定する。
     *
     * @param segment 対象線分
     * @param shape 対象2D図形
     * @param tolerance 許容誤差
     * @return 線分内のt範囲。交差なしなら空
     */
    private Optional<double[]> intersectSegmentShape2D(
        Segment3D segment, Shape2D shape, Tolerance tolerance
    ) {
        Point2D start = segment.start().xy();
        Point2D end = segment.end().xy();
        // 各図形の境界候補tを作り、範囲内の内部/境界部分をまとめる。
        return switch (shape) {
            case PointShape2D point -> pointRange(start, end, point.point(), tolerance);
            case LineShape2D line -> segmentRange(start, end, line.start(), line.end(), tolerance);
            case Rectangle2D rectangle -> rangeForBoundary(
                start, end, rectangleCandidates(start, end, rectangle),
                p -> contains2D(p, rectangle, tolerance).isInsideOrBoundary()
            );
            case Polygon2D polygon -> rangeForBoundary(
                start, end, polygonCandidates(start, end, polygon),
                p -> contains2D(p, polygon, tolerance).isInsideOrBoundary()
            );
            case Circle2D circle -> rangeForBoundary(
                start, end, circleBoundaryTs(start, end, circle),
                p -> contains2D(p, circle, tolerance).isInsideOrBoundary()
            );
            case Ellipse2D ellipse -> rangeForBoundary(
                start, end, ellipseBoundaryTs(start, end, ellipse),
                p -> contains2D(p, ellipse, tolerance).isInsideOrBoundary()
            );
            case Sector2D sector -> rangeForBoundary(
                start, end, sectorCandidates(start, end, sector),
                p -> contains2D(p, sector, tolerance).isInsideOrBoundary()
            );
        };
    }

    /**
     * XY点を2D図形の種類ごとに包含判定する。
     *
     * @param point 判定点
     * @param shape 対象2D図形
     * @param tolerance 許容誤差
     * @return 包含状態
     */
    private Containment contains2D(Point2D point, Shape2D shape, Tolerance tolerance) {
        // 各図形の内部判定を共通の3状態へ変換する。
        double eps = tolerance.epsilon();
        return switch (shape) {
            case PointShape2D target -> point.distanceTo(target.point()) <= eps
                ? Containment.ON_BOUNDARY : Containment.OUTSIDE;
            case LineShape2D target -> pointOnSegment(point, target.start(), target.end(), eps)
                ? Containment.ON_BOUNDARY : Containment.OUTSIDE;
            case Rectangle2D target -> rectangleContainment(point, target, eps);
            case Polygon2D target -> polygonContainment(point, target, eps);
            case Circle2D target -> circleContainment(point, target, eps);
            case Ellipse2D target -> ellipseContainment(point, target, eps);
            case Sector2D target -> sectorContainment(point, target, eps);
        };
    }

    /**
     * 線分上の点への最近接位置をtで求め、許容誤差内なら交差とする。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param point 対象点
     * @param tolerance 許容誤差
     * @return 点に対応するt範囲。交差なしなら空
     */
    private Optional<double[]> pointRange(
        Point2D start, Point2D end, Point2D point, Tolerance tolerance
    ) {
        Point2D delta = end.subtract(start);
        double lengthSquared = delta.lengthSquared();
        // 線分上の点への最近接パラメータを求め、許容誤差内なら交差とする。
        double t = lengthSquared == 0.0
            ? 0.0
            : point.subtract(start).dot(delta) / lengthSquared;
        t = Math.max(0.0, Math.min(1.0, t));
        Point2D closest = start.addScaled(delta, t);
        return closest.distanceTo(point) <= tolerance.epsilon()
            ? Optional.of(new double[]{t, t})
            : Optional.empty();
    }

    /**
     * 2つの線分の交差t範囲を求める。
     *
     * @param a 第1線分の始点
     * @param b 第1線分の終点
     * @param c 第2線分の始点
     * @param d 第2線分の終点
     * @param tolerance 許容誤差
     * @return 第1線分上のt範囲。交差なしなら空
     */
    private Optional<double[]> segmentRange(
        Point2D a, Point2D b, Point2D c, Point2D d, Tolerance tolerance
    ) {
        Optional<double[]> range = segmentSegmentRange(a, b, c, d, tolerance.epsilon());
        return range;
    }

    /**
     * 境界候補と線分端点の間で、図形に含まれるt区間を求める。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param candidates 境界交点のt候補
     * @param contains t位置が図形内/境界か判定する条件
     * @return 含まれるt範囲。交差なしなら空
     */
    private Optional<double[]> rangeForBoundary(
        Point2D start, Point2D end, List<Double> candidates, Predicate<Point2D> contains
    ) {
        // 縮退線分は始点だけを判定し、候補列を作らない。
        if (start.equals(end)) {
            return contains.test(start)
                ? Optional.of(new double[]{0.0, 0.0})
                : Optional.empty();
        }
        // 境界交点候補と端点を並べ、区間の中点も調べて内部区間を拾う。
        List<Double> ts = new ArrayList<>(candidates);
        ts.add(0.0);
        ts.add(1.0);
        ts.removeIf(t -> t < 0.0 || t > 1.0);
        Collections.sort(ts);
        double first = Double.POSITIVE_INFINITY;
        double last = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < ts.size(); i++) {
            double t = ts.get(i);
            if (contains.test(start.addScaled(end.subtract(start), t))) {
                first = Math.min(first, t);
                last = Math.max(last, t);
            }
            if (i + 1 < ts.size()) {
                double next = ts.get(i + 1);
                double mid = (t + next) / 2.0;
                if (contains.test(start.addScaled(end.subtract(start), mid))) {
                    first = Math.min(first, mid);
                    last = Math.max(last, mid);
                }
            }
        }
        return first <= last
            ? Optional.of(new double[]{first, last})
            : Optional.empty();
    }

    /**
     * 線分と矩形の4辺との交点t候補を返す。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param rectangle 対象矩形
     * @return t候補
     */
    private List<Double> rectangleCandidates(
        Point2D start, Point2D end, Rectangle2D rectangle
    ) {
        Point2D min = rectangle.min();
        Point2D max = rectangle.max();
        List<Double> result = new ArrayList<>();
        addSegmentRange(result, start, end, min, new Point2D(max.x(), min.y()));
        addSegmentRange(result, start, end, new Point2D(max.x(), min.y()), max);
        addSegmentRange(result, start, end, max, new Point2D(min.x(), max.y()));
        addSegmentRange(result, start, end, new Point2D(min.x(), max.y()), min);
        return result;
    }

    /**
     * 線分と多角形の各辺との交点t候補を返す。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param polygon 対象多角形
     * @return t候補
     */
    private List<Double> polygonCandidates(
        Point2D start, Point2D end, Polygon2D polygon
    ) {
        List<Point2D> vertices = polygon.vertices();
        List<Double> result = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) {
            addSegmentRange(result, start, end, vertices.get(i), vertices.get((i + 1) % vertices.size()));
        }
        return result;
    }

    /**
     * 線分と円の境界交点t候補を二次方程式で求める。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param circle 対象円
     * @return t候補
     */
    private List<Double> circleBoundaryTs(Point2D start, Point2D end, Circle2D circle) {
        // 円との交点は二次方程式のt候補として得る。
        Point2D f = start.subtract(circle.center());
        Point2D d = end.subtract(start);
        double a = d.lengthSquared();
        if (a == 0.0) {
            return Math.abs(f.length() - circle.radius()) <= 1e-9
                ? List.of(0.0) : List.of();
        }
        double b = 2.0 * f.dot(d);
        double c = f.lengthSquared() - circle.radius() * circle.radius();
        double disc = b * b - 4.0 * a * c;
        if (disc < 0.0) {
            return List.of();
        }
        double root = Math.sqrt(disc);
        return List.of((-b - root) / (2.0 * a), (-b + root) / (2.0 * a));
    }

    /**
     * 回転・軸長を正規化した座標で、線分と楕円の境界交点を求める。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param ellipse 対象楕円
     * @return t候補
     */
    private List<Double> ellipseBoundaryTs(Point2D start, Point2D end, Ellipse2D ellipse) {
        // 回転・軸長を正規化した局所座標で単位円の二次方程式に変換する。
        double cos = Math.cos(ellipse.rotationRad());
        double sin = Math.sin(ellipse.rotationRad());
        Point2D localStart = toEllipseLocal(start, ellipse, cos, sin);
        Point2D localEnd = toEllipseLocal(end, ellipse, cos, sin);
        Point2D d = localEnd.subtract(localStart);
        double a = d.lengthSquared();
        if (a == 0.0) {
            return localStart.lengthSquared() <= 1.0 + 1e-9
                ? List.of(0.0) : List.of();
        }
        double b = 2.0 * localStart.dot(d);
        double c = localStart.lengthSquared() - 1.0;
        double disc = b * b - 4.0 * a * c;
        if (disc < 0.0) {
            return List.of();
        }
        double root = Math.sqrt(disc);
        return List.of((-b - root) / (2.0 * a), (-b + root) / (2.0 * a));
    }

    /**
     * 線分と扇形の円弧・角度境界との交点t候補を返す。
     *
     * @param start 線分始点
     * @param end 線分終点
     * @param sector 対象扇形
     * @return t候補
     */
    private List<Double> sectorCandidates(
        Point2D start, Point2D end, Sector2D sector
    ) {
        // 円弧交点と左右の角度境界線との交点を候補にする。
        List<Double> result = new ArrayList<>(circleBoundaryTs(
            start, end, new Circle2D(sector.center(), sector.radius())
        ));
        double startAngle = sector.startAngleRad();
        addRayRange(result, start, end, sector.center(), startAngle, sector.radius());
        addRayRange(result, start, end, sector.center(), startAngle + sector.sweepAngleRad(), sector.radius());
        return result;
    }

    /**
     * 線分と中心から角度方向へ伸びる半径線の交点を候補に追加する。
     *
     * @param result t候補の追加先
     * @param start 線分始点
     * @param end 線分終点
     * @param center 扇形の中心
     * @param angle 半径線の角度
     * @param radius 半径線の長さ
     */
    private void addRayRange(
        List<Double> result, Point2D start, Point2D end,
        Point2D center, double angle, double radius
    ) {
        Point2D rayEnd = new Point2D(
            center.x() + radius * Math.cos(angle),
            center.y() + radius * Math.sin(angle)
        );
        addSegmentRange(result, start, end, center, rayEnd);
    }

    /**
     * 2線分の交差t範囲を候補リストへ追加する。
     *
     * @param result t候補の追加先
     * @param a 第1線分の始点
     * @param b 第1線分の終点
     * @param c 第2線分の始点
     * @param d 第2線分の終点
     */
    private void addSegmentRange(
        List<Double> result, Point2D a, Point2D b, Point2D c, Point2D d
    ) {
        Optional<double[]> range = segmentSegmentRange(a, b, c, d, 1e-9);
        range.ifPresent(r -> {
            result.add(r[0]);
            result.add(r[1]);
        });
    }

    /**
     * 2線分の交差を、交差パラメータと平行・重なりの分岐で求める。
     *
     * @param a 第1線分の始点
     * @param b 第1線分の終点
     * @param c 第2線分の始点
     * @param d 第2線分の終点
     * @param eps 許容誤差
     * @return 第1線分上のt範囲。交差なしなら空
     */
    private Optional<double[]> segmentSegmentRange(
        Point2D a, Point2D b, Point2D c, Point2D d, double eps
    ) {
        Point2D r = b.subtract(a);
        Point2D s = d.subtract(c);
        double denominator = r.cross(s);
        Point2D qMinusP = c.subtract(a);
        // 非平行線は交点パラメータを計算し、両線分内かを確認する。
        if (Math.abs(denominator) > eps) {
            double t = qMinusP.cross(s) / denominator;
            double u = qMinusP.cross(r) / denominator;
            if (t >= -eps && t <= 1.0 + eps && u >= -eps && u <= 1.0 + eps) {
                return Optional.of(new double[]{clamp(t), clamp(t)});
            }
            return Optional.empty();
        }
        // 平行線が同一直線上にないなら交差なし。
        if (Math.abs(qMinusP.cross(r)) > eps) {
            return Optional.empty();
        }
        double rLengthSquared = r.lengthSquared();
        if (rLengthSquared == 0.0) {
            return pointOnSegment(a, c, d, eps)
                ? Optional.of(new double[]{0.0, 0.0}) : Optional.empty();
        }
        double t0 = qMinusP.dot(r) / rLengthSquared;
        double t1 = c.add(s).subtract(a).dot(r) / rLengthSquared;
        double lower = Math.max(0.0, Math.min(t0, t1));
        double upper = Math.min(1.0, Math.max(t0, t1));
        return lower <= upper + eps
            ? Optional.of(new double[]{clamp(lower), clamp(upper)})
            : Optional.empty();
    }

    /**
     * 点が軸平行矩形の内部・境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param rectangle 対象矩形
     * @param eps 許容誤差
     * @return 包含状態
     */
    private Containment rectangleContainment(Point2D point, Rectangle2D rectangle, double eps) {
        Point2D min = rectangle.min();
        Point2D max = rectangle.max();
        if (point.x() < min.x() - eps || point.x() > max.x() + eps
            || point.y() < min.y() - eps || point.y() > max.y() + eps) {
            return Containment.OUTSIDE;
        }
        if (Math.abs(point.x() - min.x()) <= eps || Math.abs(point.x() - max.x()) <= eps
            || Math.abs(point.y() - min.y()) <= eps || Math.abs(point.y() - max.y()) <= eps) {
            return Containment.ON_BOUNDARY;
        }
        return Containment.INSIDE;
    }

    /**
     * 点が多角形の辺上・内部・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param polygon 対象多角形
     * @param eps 許容誤差
     * @return 包含状態
     */
    private Containment polygonContainment(Point2D point, Polygon2D polygon, double eps) {
        // 辺上を先に判定し、非凸でもレイ交差で内外を判定する。
        List<Point2D> vertices = polygon.vertices();
        for (int i = 0; i < vertices.size(); i++) {
            if (pointOnSegment(point, vertices.get(i), vertices.get((i + 1) % vertices.size()), eps)) {
                return Containment.ON_BOUNDARY;
            }
        }
        boolean inside = false;
        for (int i = 0, j = vertices.size() - 1; i < vertices.size(); j = i++) {
            Point2D a = vertices.get(i);
            Point2D b = vertices.get(j);
            if ((a.y() > point.y()) != (b.y() > point.y())
                && point.x() < (b.x() - a.x()) * (point.y() - a.y()) / (b.y() - a.y()) + a.x()) {
                inside = !inside;
            }
        }
        return inside ? Containment.INSIDE : Containment.OUTSIDE;
    }

    /**
     * 点が円の内部・境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param circle 対象円
     * @param eps 許容誤差
     * @return 包含状態
     */
    private Containment circleContainment(Point2D point, Circle2D circle, double eps) {
        double distance = point.distanceTo(circle.center());
        if (Math.abs(distance - circle.radius()) <= eps) {
            return Containment.ON_BOUNDARY;
        }
        return distance < circle.radius() ? Containment.INSIDE : Containment.OUTSIDE;
    }

    /**
     * 点が楕円の内部・境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param ellipse 対象楕円
     * @param eps 許容誤差
     * @return 包含状態
     */
    private Containment ellipseContainment(Point2D point, Ellipse2D ellipse, double eps) {
        // 単位楕円に正規化したqが1なら境界、q<1なら内部。
        double cos = Math.cos(ellipse.rotationRad());
        double sin = Math.sin(ellipse.rotationRad());
        Point2D local = toEllipseLocal(point, ellipse, cos, sin);
        double q = local.lengthSquared();
        if (Math.abs(q - 1.0) <= eps) {
            return Containment.ON_BOUNDARY;
        }
        return q < 1.0 ? Containment.INSIDE : Containment.OUTSIDE;
    }

    /**
     * 点が扇形の内部・境界・外のいずれかを判定する。
     *
     * @param point 判定点
     * @param sector 対象扇形
     * @param eps 許容誤差
     * @return 包含状態
     */
    private Containment sectorContainment(Point2D point, Sector2D sector, double eps) {
        // 半径内か、角度範囲内かを順に確認し、境界は最後に判定する。
        double distance = point.distanceTo(sector.center());
        if (distance > sector.radius() + eps) {
            return Containment.OUTSIDE;
        }
        double angle = Math.atan2(point.y() - sector.center().y(), point.x() - sector.center().x());
        if (!angleInSector(angle, sector.startAngleRad(), sector.sweepAngleRad(), eps)) {
            return Containment.OUTSIDE;
        }
        if (Math.abs(distance - sector.radius()) <= eps
            || angleOnSectorBoundary(angle, sector.startAngleRad(), sector.sweepAngleRad(), eps)) {
            return Containment.ON_BOUNDARY;
        }
        return Containment.INSIDE;
    }

    /**
     * 点を楕円の回転・軸長で正規化した局所座標へ変換する。
     *
     * @param point 元のXY点
     * @param ellipse 対象楕円
     * @param cos 回転角の余弦
     * @param sin 回転角の正弦
     * @return 局所座標
     */
    private Point2D toEllipseLocal(
        Point2D point, Ellipse2D ellipse, double cos, double sin
    ) {
        double dx = point.x() - ellipse.center().x();
        double dy = point.y() - ellipse.center().y();
        return new Point2D(
            (dx * cos + dy * sin) / ellipse.semiMajor(),
            (-dx * sin + dy * cos) / ellipse.semiMinor()
        );
    }

    /**
     * 角度が扇形の角度範囲内か判定する。
     *
     * @param angle 判定角度
     * @param start 開始角度
     * @param sweep 角度幅
     * @param eps 許容誤差
     * @return 範囲内ならtrue
     */
    private boolean angleInSector(
        double angle, double start, double sweep, double eps
    ) {
        // 0〜2πへ正規化してラップアラウンドを吸収する。
        double delta = normalize(angle - start);
        return delta <= Math.abs(sweep) + eps || Math.abs(sweep) >= 2.0 * Math.PI - eps;
    }

    /**
     * 角度が扇形の開始/終了境界にあるか判定する。
     *
     * @param angle 判定角度
     * @param start 開始角度
     * @param sweep 角度幅
     * @param eps 許容誤差
     * @return 境界上ならtrue
     */
    private boolean angleOnSectorBoundary(
        double angle, double start, double sweep, double eps
    ) {
        double startDelta = Math.abs(normalize(angle - start));
        double endDelta = Math.abs(normalize(angle - (start + sweep)));
        return startDelta <= eps || endDelta <= eps;
    }

    /**
     * 角度を0以上2π未満へ正規化する。
     *
     * @param angle 元の角度
     * @return 正規化された角度
     */
    private double normalize(double angle) {
        double twoPi = 2.0 * Math.PI;
        double result = angle % twoPi;
        return result < 0.0 ? result + twoPi : result;
    }

    /**
     * 点が有限線分の許容誤差内にあるか判定する。
     *
     * @param point 判定点
     * @param start 線分始点
     * @param end 線分終点
     * @param eps 許容誤差
     * @return 線分上ならtrue
     */
    private boolean pointOnSegment(
        Point2D point, Point2D start, Point2D end, double eps
    ) {
        Point2D segment = end.subtract(start);
        Point2D offset = point.subtract(start);
        // 縮退線分は始点との距離だけで判定する。
        if (segment.lengthSquared() == 0.0) {
            return point.distanceTo(start) <= eps;
        }
        if (Math.abs(segment.cross(offset)) > eps * segment.length()) {
            return false;
        }
        double projection = offset.dot(segment);
        return projection >= -eps * segment.length()
            && projection <= segment.lengthSquared() + eps * segment.length();
    }

    /**
     * 線分とプリズムのZ範囲の交差t範囲を求める。
     *
     * @param segment 対象線分
     * @param minZ 下端面の高さ
     * @param maxZ 上端面の高さ
     * @param tolerance 許容誤差
     * @return Z範囲内のt範囲。交差なしなら空
     */
    private Optional<double[]> zRange(
        Segment3D segment, double minZ, double maxZ, Tolerance tolerance
    ) {
        double startZ = segment.start().z();
        double deltaZ = segment.delta().z();
        // Z方向がほぼ一定なら、始点が高さ範囲内かを判定する。
        if (Math.abs(deltaZ) <= tolerance.epsilon()) {
            return startZ >= minZ - tolerance.epsilon()
                && startZ <= maxZ + tolerance.epsilon()
                ? Optional.of(new double[]{0.0, 1.0}) : Optional.empty();
        }
        double t1 = (minZ - startZ) / deltaZ;
        double t2 = (maxZ - startZ) / deltaZ;
        double lower = Math.max(0.0, Math.min(t1, t2));
        double upper = Math.min(1.0, Math.max(t1, t2));
        return lower <= upper ? Optional.of(new double[]{lower, upper}) : Optional.empty();
    }

    /**
     * 2つのt範囲の共通部分を求める。
     *
     * @param first 第1のt範囲
     * @param second 第2のt範囲
     * @return 共通t範囲。重なら空
     */
    private Optional<double[]> intersectRanges(double[] first, double[] second) {
        // XYとZの共通t区間を求め、重ならプリズム交差とする。
        double lower = Math.max(first[0], second[0]);
        double upper = Math.min(first[1], second[1]);
        return lower <= upper ? Optional.of(new double[]{lower, upper}) : Optional.empty();
    }

    /**
     * tを線分パラメータの[0,1]へ丸める。
     *
     * @param value 元のt
     * @return 0以上1以下のt
     */
    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }
}
