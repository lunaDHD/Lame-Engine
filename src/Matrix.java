public class Matrix {
    double[][] matrix = new double[4][4];
    public Matrix(double[][] matrix) {
        if (matrix.length == 4 && matrix[0].length == 4) {
            this.matrix = matrix;
        } else  {
            throw new RuntimeException("Matrix must be 4x4");
        }
    }
    public Matrix() {}
    public Matrix mult(Matrix other) {
        double[][] matrix = new double[this.matrix.length][this.matrix[0].length];
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[0].length; j++) {
                double val = 0;
                for (int k = 0; k < matrix.length; k++) {
                    val += this.matrix[i][k] * other.matrix[k][j];
                }
                matrix[i][j] = val;
            }
        }
        return new Matrix(matrix);
    }
    public Vector mult(Vector other) {
        return new Vector(matrix[0][0] * other.x + matrix[0][1] * other.y + matrix[0][2] * other.z + matrix[0][3] * other.w,
                matrix[1][0] * other.x + matrix[1][1] * other.y + matrix[1][2] * other.z + matrix[1][3] * other.w,
                matrix[2][0] * other.x + matrix[2][1] * other.y + matrix[2][2] * other.z + matrix[2][3] * other.w,
                matrix[3][0] * other.x + matrix[3][1] * other.y + matrix[3][2] * other.z + matrix[3][3] * other.w);
    }
}
