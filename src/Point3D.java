public class Point3D {
    double x;
    double y;
    double z;
    public Point3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }
    public Point3D(Vector vec) {
        this.x = vec.x;
        this.y = vec.y;
        this.z = vec.z;
    }
}
