package graphics.mesh;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import transforms.Point3D;

import java.util.ArrayList;
import java.util.List;

public final class Sphere extends Solid {

    public Sphere() {
        this(12, 20, 0.4);
    }

    public Sphere(int stacks, int slices, double radius) {
        super(createVertices(stacks, slices, radius), createIndices(stacks, slices));
    }

    private static VertexBuffer createVertices(int stacks, int slices, double radius) {
        List<Point3D> vertices = new ArrayList<>();

        // 0: Horní pól
        vertices.add(new Point3D(0.0, 0.0, radius));

        // Mezilehlé rovnoběžky (stacks - 1 kružnic)
        for (int i = 1; i < stacks; i++) {
            double phi = Math.PI * i / stacks; // 0 .. PI
            double z = radius * Math.cos(phi);
            double r = radius * Math.sin(phi);

            for (int j = 0; j < slices; j++) {
                double theta = 2.0 * Math.PI * j / slices;
                double x = r * Math.cos(theta);
                double y = r * Math.sin(theta);
                vertices.add(new Point3D(x, y, z));
            }
        }

        // Poslední index: Dolní pól
        vertices.add(new Point3D(0.0, 0.0, -radius));
        return new VertexBuffer(vertices.toArray(new Point3D[0]));
    }

    private static IndexBuffer createIndices(int stacks, int slices) {
        List<Integer> indices = new ArrayList<>();
        int topPole = 0;
        int bottomPole = 1 + (stacks - 1) * slices;

        // Napojení horního pólu na první rovnoběžku
        for (int j = 0; j < slices; j++) {
            int nextJ = (j + 1) % slices;
            indices.add(topPole);
            indices.add(1 + j);

            indices.add(1 + j);
            indices.add(1 + nextJ);
        }

        // Vnitřní pásy (rovnoběžky a poledníky)
        for (int i = 0; i < stacks - 2; i++) {
            int rowStart = 1 + i * slices;
            int nextRowStart = 1 + (i + 1) * slices;

            for (int j = 0; j < slices; j++) {
                int nextJ = (j + 1) % slices;

                // Poledník dolů
                indices.add(rowStart + j);
                indices.add(nextRowStart + j);

                // Rovnoběžka na další kružnici
                indices.add(nextRowStart + j);
                indices.add(nextRowStart + nextJ);
            }
        }

        // Napojení poslední rovnoběžky na dolní pól
        int lastRowStart = 1 + (stacks - 2) * slices;
        for (int j = 0; j < slices; j++) {
            indices.add(lastRowStart + j);
            indices.add(bottomPole);
        }

        return new IndexBuffer(indices.stream().mapToInt(Integer::intValue).toArray());
    }
}