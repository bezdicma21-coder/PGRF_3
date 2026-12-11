package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

public final class Pyramid extends Solid {

    public Pyramid() {
        super(
                new VertexBuffer(
                        new Point3D(-0.35, -0.35, -0.35), // 0: podstava
                        new Point3D( 0.35, -0.35, -0.35), // 1: podstava
                        new Point3D( 0.35,  0.35, -0.35), // 2: podstava
                        new Point3D(-0.35,  0.35, -0.35), // 3: podstava
                        new Point3D( 0.00,  0.00,  0.45)  // 4: vrchol
                ),
                new IndexBuffer(
                        // Podstava
                        0, 1, 1, 2, 2, 3, 3, 0,
                        // Boční hrany k vrcholu
                        0, 4, 1, 4, 2, 4, 3, 4
                )
        );
    }
}