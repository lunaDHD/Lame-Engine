public class Model {
    Transform local;
    Polygon3D[] polys;
    public Model(Polygon3D[] polys) {
        this.polys = polys;
        this.local = new Transform();
    }
    public Model(Polygon3D[] polys, Transform local) {
        this.polys = polys;
        this.local = local;
    }
    public Polygon3D[] toPolys() {
        Matrix transMatrix = local.toMatrix();
        return applyTransform(transMatrix).polys;
    }
    public Model applyTransform(Matrix mat) {
        Polygon3D[] newPolys = new Polygon3D[polys.length];
        for (int i = 0; i < polys.length; i++) {
            newPolys[i] = polys[i].manipulate(mat);
        }
        return new Model(newPolys, new Transform());
    }
}
