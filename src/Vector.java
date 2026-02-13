public class Vector {
    double x;
    double y;
    double z;
    double w;
    public Vector(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = 1;
    }
    public Vector(double x, double y, double z, double w) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.w = w;
    }
    public Vector(Point3D point) {
        this.x = point.x;
        this.y = point.y;
        this.z = point.z;
        this.w = 1;
    }
    public Vector negate() {
        return new Vector(-x, -y, -z, w);
    }
}
