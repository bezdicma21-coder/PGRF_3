package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public final class Cone extends Solid {

    public Cone() {
        this(24, 0.35, 0.8);
    }

    public Cone(int segments, double radius, double height) {
        super(createVertices(segments, radius, height), createIndices(segments));
    }

    private static VertexBuffer createVertices(int segments, double radius, double height) {
        List<Point3D> vertices = new ArrayList<>(segments + 1);
        double halfHeight = height / 2.0;

        // Vrcholy kruhové podstavy (indexy 0 .. segments - 1)
        for (int i = 0; i < segments; i++) {
            double angle = 2.0 * Math.PI * i / segments;
            double x = radius * Math.cos(angle);
            double y = radius * Math.sin(angle);
            vertices.add(new Point3D(x, y, -halfHeight));
        }

        // Vrchol kužele (index = segments)
        vertices.add(new Point3D(0.0, 0.0, halfHeight));
        return new VertexBuffer(vertices.toArray(new Point3D[0]));
    }

    private static IndexBuffer createIndices(int segments) {
        int[] indices = new int[segments * 4];
        int apexIndex = segments;
        int ptr = 0;

        for (int i = 0; i < segments; i++) {
            int next = (i + 1) % segments;
            // Obvod podstavy
            indices[ptr++] = i;
            indices[ptr++] = next;
            // Hrana k vrcholu
            indices[ptr++] = i;
            indices[ptr++] = apexIndex;
        }
        return new IndexBuffer(indices);
    }
}