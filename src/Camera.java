public class Camera {
    double fov = 0.5 * Math.PI;
    Transform transform = new Transform();
    double near = 0.1;
    double far = 100;
    public Camera(double fov, Transform transform, double near, double far) {
        this.fov = fov;
        this.transform = transform;
        this.near = near;
        this.far = far;
    }
    public Camera() {}
    public Matrix getCameraMatrix() {
        return new Transform(-transform.getRotationAngle(), transform.getRotationVector().negate(), transform.getTranslation().negate(), transform.getScale().negate()).toMatrix();
    }
    public Matrix getPerspectiveMatrix(int width, int height) {
        return new Matrix(new double[][]{
                {Math.tan(fov / 2) / (((double) width) / ((double) height)), 0, 0, 0},
                {0, 1 / Math.tan(fov / 2), 0, 0},
                {0, 0, (near + far) / (near - far), (2 * near * far) / (near - far)},
                {0, 0, -1, 0}
        });
    }

}
