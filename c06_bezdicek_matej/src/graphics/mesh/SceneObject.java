package graphics.mesh;

import transforms.Mat4;
import transforms.Mat4Identity;

import java.awt.Color;

public class SceneObject {

    private final String name;
    private final Solid solid;
    private final Color defaultColor;
    private final Mat4 initialModel;
    private Mat4 model;

    public SceneObject(String name, Solid solid, Color defaultColor, Mat4 initialModel) {
        this.name = name;
        this.solid = solid;
        this.defaultColor = defaultColor;
        this.initialModel = initialModel != null ? initialModel : new Mat4Identity();
        this.model = this.initialModel;
    }

    public String getName() {
        return name;
    }

    public Solid getSolid() {
        return solid;
    }

    public Color getDefaultColor() {
        return defaultColor;
    }

    public Mat4 getModel() {
        return model;
    }

    public void setModel(Mat4 model) {
        this.model = model;
    }

    public void reset() {
        this.model = initialModel;
    }
}