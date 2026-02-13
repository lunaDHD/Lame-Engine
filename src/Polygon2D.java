import java.awt.*;

public class Polygon2D {
    public Point2D[] points;
    public Color color;
    public Polygon2D(Point2D[] points, Color color) {
        this.points = points;
        this.color = color;
    }
    public int[] getXList(int XScalar) {
        int[] xList = new int[points.length];
        for (int i = 0; i < points.length; i++) {
            xList[i] = (int) Math.round((points[i].x * XScalar) + ((double) XScalar / 2));
        }
        return xList;
    }
    public int[] getYList(int YScalar) {
        int[] yList = new int[points.length];
        for (int i = 0; i < points.length; i++) {
            yList[i] = (int) Math.round((points[i].y * YScalar) + ((double) YScalar / 2));
        }
        return yList;
    }

    @Override
    public String toString() {
        StringBuilder repr = new StringBuilder();
        repr.append("Polygon 2D:\n");
        for (Point2D point: points) {
            repr.append("Point at ( ").append(point.x).append(" , ").append(point.y).append(" )\n");
        }
        repr.delete(repr.length() - 1, repr.length());
        return repr.toString();
    }
    public String scaledToString(int XScalar, int YScalar) {
        StringBuilder repr = new StringBuilder();
        repr.append("Polygon 2D:\n");
        for (Point2D point: points) {
            repr.append("Point at ( ").append((point.x * XScalar) + ((double) XScalar / 2)).append(" , ").append((point.y * YScalar) + ((double) YScalar / 2)).append(" )\n");
        }
        repr.delete(repr.length() - 1, repr.length());
        return repr.toString();
    }
}
