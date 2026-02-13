public class Transform {
    private double angle;
    private Vector rot;
    private Vector trans;
    private Vector scale;
    public Transform(double angle, Vector rotationVector, Vector translation, Vector scale) {
        this.angle = angle;
        this.rot = rotationVector;
        this.trans = translation;
        this.scale = scale;
    }
    public Transform() {
        this.angle = 0;
        this.rot = new Vector(0,1,0);
        this.trans = new Vector(0, 0, 0);
        this.scale = new Vector(1, 1, 1);
        rotVectorNormalize();
    }
    public void setRotation(double angle, Vector rot) {
        this.angle = angle;
        this.rot = rot;
        rotVectorNormalize();
    }
    public void moveX(double length) {this.trans.x += length;}
    public void moveY(double length) {this.trans.y += length;}
    public void moveZ(double length) {this.trans.z += length;}
    public void setRotationAngle(double angle) {
        this.angle = angle;
    }
    public Vector getRotationVector() {
        return rot;
    }
    public double getRotationAngle() {
        return angle;
    }
    public Vector getScale() {
        return scale;
    }
    public Vector getTranslation() {
        return trans;
    }
    public void setTranslation(Vector transform) {
        this.trans = transform;
    }
    public void setScale(Vector scale) {
        this.scale = scale;
    }
    public void rotVectorNormalize() {
        double magnatude = Math.sqrt((rot.x * rot.x) + (rot.y * rot.y) + (rot.z * rot.z));
        rot = new Vector(rot.x / magnatude, rot.y / magnatude, rot.z / magnatude);
    }
    public Matrix toMatrix() {
        double c = Math.cos(angle);
        double s = Math.sin(angle);
        Matrix transMat = new Matrix(new double[][]{
                {1, 0, 0, trans.x},
                {0, 1, 0, trans.y},
                {0, 0, 1, trans.z},
                {0, 0, 0, 1}
        });
        Matrix scaleMat = new Matrix(new double[][]{
                {scale.x, 0, 0, 0},
                {0, scale.y, 0, 0},
                {0, 0, scale.z, 0},
                {0, 0, 0, 1}
        });
        Matrix rotMat = new Matrix(new double[][]{
                {(1 - c) * (rot.x * rot.x) + c, (1 - c) * (rot.x * rot.y) - (s * rot.z), (1 - c) * (rot.x * rot.z) + (s * rot.y), 0},
                {(1 - c) * (rot.x * rot.y) + (s * rot.z), (1 - c) * (rot.y * rot.y) + c, (1 - c) * (rot.y * rot.z) - (s * rot.x), 0},
                {(1 - c) * (rot.x * rot.z) - (s * rot.y), (1 - c) * (rot.y * rot.z) + (s * rot.x), (1 - c) * (rot.z * rot.z) + c, 0},
                {0,0,0,1}
        });
        return transMat.mult(rotMat.mult(scaleMat));
    }
}
