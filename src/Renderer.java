import javax.swing.*;
import javax.swing.event.DocumentListener;
import javax.swing.event.UndoableEditListener;
import javax.swing.text.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TimeZone;
import java.util.function.BooleanSupplier;

public class Renderer extends JFrame {
    int WIDTH = 500;
    int HEIGHT = 500;
    Camera camera;
    /* double fov = 1;
    double cameraX = 0;
    double cameraY = 0;
    double cameraZ = 0;
    double cameraRotX = 0;
    double cameraRotY = 0;
    double cameraRotZ = 0;
    double cex = 0;
    double cey = 0;
    double cez = 0;*/
    double angle = 0;
    Long frameTime = 0L;
    Image buffer;
    Insets insets;
    JPanel windowPanel;
    Dimension oldSize;
    ArrayList<Model> models = new ArrayList<>();
    ArrayList<Polygon2D> polyBuffer = new ArrayList<>();

    public Renderer() {
        setTitle("Cube rotating :)");
        setSize(WIDTH, HEIGHT);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        camera = new Camera();
        camera.transform.moveY(1);
        camera.transform.setRotation(-0.10 * Math.PI, new Vector(1, 0, 0));
        superCubArray(0.75, 50, 20,  0.25);
        windowPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(buffer, 0, 0, null);
            }
        };
        add(windowPanel, BorderLayout.CENTER);
        new Thread(){@Override public void run() {
            while (true) {
                renderBuffer();
            }
        }}.start();
        new Thread(){@Override public void run() {
            while (true) {
                try {
                    Thread.sleep(16);
                } catch (InterruptedException e) {throw new RuntimeException(e);}
                repaint();
            }
        }}.start();
    }
    public void cubBoy(double x, double y, double z, double scale) {
        Model cub = cube(0,0,0,scale,new Color[]{Color.ORANGE,Color.RED,Color.BLUE,Color.GREEN,Color.YELLOW,Color.WHITE});
        cub.local.setRotation(0, new Vector(1, 1, 1));
        cub.local.setTranslation(new Vector(x, y, z));
        models.add(cub);
    }
    public void superCubArray(double res, int depth, int width, double scale) {
        for (double i = 0; i < width; i += 1) {
            for (double j = -1; j >= (-depth * res) - 1; j-= res) {
                double x = (Math.ceil(i / 2) * (i % 2 == 0? -1 : 1) * res) - (width % 2 == 0 ? res / 2 : 0);
                cubBoy(x, 0, j,  scale);
            }
        }
    }

    public void renderBuffer() {
        Long currTime = System.currentTimeMillis();
        angle += (0.01) * (frameTime / 16.0);
        if (angle > 2 * Math.PI) {
            angle = 0;
        }
        for (Model model : models) {
            model.local.setRotationAngle(angle);
        }
        ArrayList<Polygon3D> polygons = new ArrayList<>();
        for (Model model : models) {
            polygons.addAll(Arrays.stream(model.toPolys()).toList());
        }
        polygons.sort((Polygon3D polygon1, Polygon3D polygon2) -> {
            double dist = getDistanceFromCamera(polygon2) - getDistanceFromCamera(polygon1);
            return (int) Math.ceil(Math.abs(dist)) * (dist > 0 ? 1 : -1);
        });
        ArrayList<Polygon2D> newBuffer = new ArrayList<>();
        for (Polygon3D poly: polygons) {
            newBuffer.add(mapPolygonTo2D(poly));
        }
        polyBuffer = newBuffer;
        frameTime = System.currentTimeMillis() - currTime;
        System.out.println(frameTime);
    }

    public void paint(Graphics g) {
        if ((oldSize == null) || (oldSize != getSize())) {
            oldSize = getSize();
            buffer = new BufferedImage(getWidth(), getHeight(),
                    BufferedImage.TYPE_INT_RGB);
        }
        if (insets == null) {
            insets = getInsets();
        }
        float width = windowPanel.getWidth();
        WIDTH = Math.round(width);
        float height = windowPanel.getHeight();
        HEIGHT = Math.round(height);
        Graphics bufferG = buffer.getGraphics();
        synchronized (models) {
            bufferG.setColor(Color.BLACK);
            bufferG.fillRect(0, 0, (int) width, (int) height);
            bufferG.setColor(Color.WHITE);
            for (Polygon2D polygon : polyBuffer) {
                bufferG.setColor(polygon.color);
                bufferG.fillPolygon(polygon.getXList(WIDTH), polygon.getYList(HEIGHT), polygon.points.length);
            }
        }
        windowPanel.repaint();
    }
    public Point2D map3DTo2D(Point3D point) {
        Vector vec = new Vector(point);
        vec = camera.getCameraMatrix().mult(vec);
        vec = camera.getPerspectiveMatrix(WIDTH, HEIGHT).mult(vec);
        return new Point2D(vec.x / vec.w, vec.y / vec.w);
    }
    public double getDistanceFromCamera(Polygon3D polygon) {
        double sx = 0, sy = 0, sz = 0;
        for (int i = 0; i < polygon.points.length; i++) {
            sx += polygon.points[i].x;
            sy += polygon.points[i].y;
            sz += polygon.points[i].z;
        }
        Vector cameraLoc = camera.transform.getTranslation().negate();
        return Math.sqrt(Math.pow(cameraLoc.x - sx / polygon.points.length, 2) + Math.pow(cameraLoc.y - sy / polygon.points.length, 2) + Math.pow(cameraLoc.z - sz / polygon.points.length, 2));
    }
    public Polygon2D mapPolygonTo2D(Polygon3D polygon) {
        Point2D[] points = new Point2D[polygon.points.length];
        for (int i = 0; i < polygon.points.length; i++) {
            points[i] = map3DTo2D(polygon.points[i]);
        }
        return new Polygon2D(points, polygon.color);
    }
    public Polygon3D square(int axis, double x, double y, double z, double scale, Color color) {
        double[] xs;
        double[] ys;
        double[] zs;
        if (axis == 1) {
            xs = new double[]{x, x, x, x};
            ys = new double[]{y + scale, y + scale, y - scale, y - scale};
            zs = new double[]{z + scale, z - scale, z - scale, z + scale};
        } else if (axis == 2) {
            xs = new double[]{x + scale, x - scale, x - scale, x + scale};
            ys = new double[]{y, y, y, y};
            zs = new double[]{z + scale, z + scale, z - scale, z - scale};
        } else {
            xs = new double[]{x + scale, x - scale, x - scale, x + scale};
            ys = new double[]{y + scale, y + scale, y - scale, y - scale};
            zs = new double[]{z, z, z, z};
        }
        return new Polygon3D(new Point3D[]{new Point3D(xs[0], ys[0], zs[0]), new Point3D(xs[1], ys[1], zs[1]), new Point3D(xs[2], ys[2], zs[2]), new Point3D(xs[3], ys[3], zs[3])}, color);
    }
    public Model cube(double x, double y, double z, double scale, Color[] colors) {
        return new Model(new Polygon3D[]{square(3, x, y, z + scale, scale, colors[0]), square(3, x, y, z - scale, scale, colors[1]), square(2, x, y + scale, z, scale, colors[2]), square(2, x, y - scale, z, scale, colors[3]), square(1, x + scale, y, z, scale, colors[4]), square(1, x - scale, y, z, scale, colors[5])});
    }
    public Model cube(double x, double y, double z, double scale, Color color) {
        return new Model(new Polygon3D[]{square(3, x, y, z + scale, scale, color), square(3, x, y, z - scale, scale, color), square(2, x, y + scale, z, scale, color), square(2, x, y - scale, z, scale, color), square(1, x + scale, y, z, scale, color), square(1, x - scale, y, z, scale, color)});
    }
    public Model cube(double x, double y, double z, double scale, Color[] colors, Transform transform) {
        return new Model(new Polygon3D[]{square(3, x, y, z + scale, scale, colors[0]), square(3, x, y, z - scale, scale, colors[1]), square(2, x, y + scale, z, scale, colors[2]), square(2, x, y - scale, z, scale, colors[3]), square(1, x + scale, y, z, scale, colors[4]), square(1, x - scale, y, z, scale, colors[5])}, transform);
    }
    public Model cube(double x, double y, double z, double scale, Color color, Transform transform) {
        return new Model(new Polygon3D[]{square(3, x, y, z + scale, scale, color), square(3, x, y, z - scale, scale, color), square(2, x, y + scale, z, scale, color), square(2, x, y - scale, z, scale, color), square(1, x + scale, y, z, scale, color), square(1, x - scale, y, z, scale, color)}, transform);
    }
}
