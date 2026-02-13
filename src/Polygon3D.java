import java.awt.*;

public class Polygon3D {
    public Point3D[] points;
    public Color color;
    public Polygon3D(Point3D[] points, Color color) {
        this.points = points;
        this.color = color;
    }
    public Polygon3D manipulate(Matrix mat) {
        Point3D[] newPoints = new Point3D[points.length];
        for (int i = 0; i < points.length; i++) {
            newPoints[i] = new Point3D(mat.mult(new Vector(points[i].x, points[i].y, points[i].z)));
        }
        return new Polygon3D(newPoints, color);
    }
    @Override
    public String toString() {
        StringBuilder repr = new StringBuilder();
        repr.append("Polygon 3D:\n");
        for (Point3D point: points) {
            repr.append("Point at ( ").append(point.x).append(" , ").append(point.y).append(" , ").append(point.z).append(" )\n");
        }
        repr.delete(repr.length() - 1, repr.length());
        return repr.toString();
    }
}
