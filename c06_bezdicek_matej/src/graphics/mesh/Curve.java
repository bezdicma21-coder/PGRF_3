package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class Curve extends Solid {

    private static final int SEGMENTS = 24;

    protected Curve(Cubic cubic) {
        super(
                new VertexBuffer(getVertices(cubic)),
                new IndexBuffer(getIndices())
        );
    }

    public Curve(Mat4 basic, Point3D[] points) {
        this(new Cubic(basic, points));
    }

    private static int[] getIndices() {
        int[] edges = new int[SEGMENTS * 2];
        for (int i = 0; i < SEGMENTS; i++) {
            edges[i * 2] = i;
            edges[i * 2 + 1] = i + 1;
        }
        return edges;
    }

    private static Point3D[] getVertices(Cubic cubic) {
        Point3D[] vertices = new Point3D[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            vertices[i] = cubic.compute((double) i / SEGMENTS);
        }
        return vertices;
    }

    public static Curve ferguson() {
        // Koncove body v protilehlych vrcholech krychle (-0.35, -0.35, -0.35) a (0.35, 0.35, 0.35)
        // Zbyvajici dva vektory urcuji tecny ve vrcholech -> zakriveni v prostoru
        return new Curve(
                Cubic.FERGUSON,
                new Point3D[] {
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.35, 0.35, 0.35),
                        new Point3D(1.4, -0.8, 1.2),
                        new Point3D(-0.8, 1.4, 1.2)
                }
        );
    }

    public static Curve bezier() {
        // Koncove body v protilehlych vrcholech krychle (-0.35, -0.35, -0.35) a (0.35, 0.35, 0.35)
        return new Curve(
                Cubic.BEZIER,
                new Point3D[] {
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(-0.9, 0.7, 0.6),
                        new Point3D(0.9, -0.7, -0.4),
                        new Point3D(0.35, 0.35, 0.35)
                }
        );
    }

    public static Curve coons() {
        // Ridici body vychazejici z protilehlych vrcholu krychle (-0.35, -0.35, -0.35) a (0.35, 0.35, 0.35)
        return new Curve(
                Cubic.COONS,
                new Point3D[] {
                        new Point3D(-0.35, -0.35, -0.35),
                        new Point3D(0.7, -0.8, 0.8),
                        new Point3D(-0.7, 0.8, -0.6),
                        new Point3D(0.35, 0.35, 0.35)
                }
        );
    }

}