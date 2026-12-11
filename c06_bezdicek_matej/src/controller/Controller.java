package controller;

import graphics.buffer.IndexBuffer;
import graphics.buffer.VertexBuffer;
import graphics.mesh.Arrow;
import graphics.mesh.Cone;
import graphics.mesh.Cube;
import graphics.mesh.Curve;
import graphics.mesh.Pyramid;
import graphics.mesh.SceneObject;
import graphics.mesh.Sphere;
import graphics.rasterizer.GraphicsLineRasterizer;
import graphics.rasterizer.LineClipper;
import graphics.rasterizer.WireframeMeshRenderer;
import graphics.viewport.Viewport;
import transforms.*;
import view.Canvas;
import view.gui.Toolbar;

import java.awt.Color;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.SwingUtilities;
import javax.swing.event.PopupMenuEvent;
import javax.swing.event.PopupMenuListener;

import static javax.swing.JComponent.WHEN_IN_FOCUSED_WINDOW;
import static javax.swing.KeyStroke.getKeyStroke;

public class Controller {

    private static final double PICK_THRESHOLD_PX = 25.0;
    private static final double TRANSLATE_STEP = 0.1;
    private static final double ROTATE_STEP = Math.toRadians(10.0);
    private static final double SCALE_UP = 1.1;
    private static final double SCALE_DOWN = 1.0 / 1.1;

    private final Arrow arrow;
    private final List<SceneObject> sceneObjects = new ArrayList<>();
    private SceneObject selectedObject;

    private final Canvas canvas;
    private final Toolbar toolbar;
    private final CameraController cameraController;
    private final WireframeMeshRenderer meshRenderer;
    private final Viewport viewport;

    public Controller(Canvas canvas, Toolbar toolbar) {
        this.canvas = canvas;
        this.toolbar = toolbar;
        this.canvas.setFocusable(true);
        int width = canvas.getRaster().getWidth();
        int height = canvas.getRaster().getHeight();
        this.meshRenderer = new WireframeMeshRenderer(
                new GraphicsLineRasterizer(canvas.getRaster()),
                width,
                height
        );
        this.viewport = new Viewport(width, height);
        this.arrow = new Arrow();

        Mat4 cubeInitialModel = new Mat4RotZ(Math.toRadians(45.0)).mul(new Mat4Transl(0.0, -1.6, 0.0));

        sceneObjects.add(new SceneObject(
                "Krychle",
                new Cube(),
                Color.ORANGE,
                cubeInitialModel
        ));
        sceneObjects.add(new SceneObject(
                "Pyramida",
                new Pyramid(),
                Color.CYAN,
                new Mat4Transl(0.0, -0.8, 0.0)
        ));
        sceneObjects.add(new SceneObject(
                "Kužel",
                new Cone(),
                Color.MAGENTA,
                new Mat4Transl(0.0, 0.0, 0.0)
        ));
        sceneObjects.add(new SceneObject(
                "Koule",
                new Sphere(),
                Color.GREEN,
                new Mat4Transl(0.0, 0.8, 0.0)
        ));
        sceneObjects.add(new SceneObject(
                "Fergusonova kubika",
                Curve.ferguson(),
                new Color(255, 105, 180),
                cubeInitialModel
        ));
        sceneObjects.add(new SceneObject(
                "Bézierova kubika",
                Curve.bezier(),
                new Color(100, 200, 255),
                cubeInitialModel
        ));
        sceneObjects.add(new SceneObject(
                "Coonsova kubika",
                Curve.coons(),
                Color.WHITE,
                cubeInitialModel
        ));

        for (SceneObject obj : sceneObjects) {
            toolbar.registerShapeOption(obj.getName());
            toolbar.getShapeOptions().get(obj.getName()).setSelected(true);
        }
        toolbar.getAxesCheckBox().setSelected(true);

        this.cameraController = new CameraController(canvas, this::render, 0.1, 100.0);
    }

    public void init() {
        registerToolbarActions();
        registerShapesPopupListener();
        registerInputListeners();
        registerResetShortcut();
        restoreCanvasFocus();
        render();
    }

    private void registerToolbarActions() {
        toolbar.getAxesCheckBox().addActionListener(_ -> {
            restoreCanvasFocus();
            render();
        });
        toolbar.getArrowCheckBox().addActionListener(_ -> {
            restoreCanvasFocus();
            render();
        });
        toolbar.getResetButton().addActionListener(_ -> {
            restoreCanvasFocus();
            resetScene();
        });
        toolbar.getShapesButton().addActionListener(_ -> showShapesMenu());
        toolbar.getProjectionButton().addActionListener(_ -> {
            cameraController.toggleProjection();
            updateProjectionLabel();
            restoreCanvasFocus();
            render();
        });
        for (SceneObject obj : sceneObjects) {
            toolbar.getShapeOptions().get(obj.getName()).addActionListener(_ -> {
                if (selectedObject == obj && !toolbar.getShapeOptions().get(obj.getName()).isSelected()) {
                    selectedObject = null;
                }
                render();
            });
        }
    }

    private void updateProjectionLabel() {
        toolbar.getProjectionButton().setText(
                cameraController.isPerspective() ? "Projekce: Perspektivní" : "Projekce: Pravoúhlá"
        );
    }

    private void showShapesMenu() {
        toolbar.getShapesPopup().show(
                toolbar.getShapesButton(), 0,
                toolbar.getShapesButton().getHeight()
        );
    }

    private void restoreCanvasFocus() {
        SwingUtilities.invokeLater(canvas::requestFocusInWindow);
    }

    private void registerShapesPopupListener() {
        toolbar.getShapesPopup().addPopupMenuListener(new PopupMenuListener() {
            @Override
            public void popupMenuCanceled(PopupMenuEvent e) {
                restoreCanvasFocus();
            }

            @Override
            public void popupMenuWillBecomeVisible(PopupMenuEvent e) {}

            @Override
            public void popupMenuWillBecomeInvisible(PopupMenuEvent e) {
                restoreCanvasFocus();
            }
        });
    }

    private void registerResetShortcut() {
        canvas.getInputMap(WHEN_IN_FOCUSED_WINDOW).put(getKeyStroke(KeyEvent.VK_R, 0), "resetScene");
        canvas.getActionMap().put("resetScene", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetScene();
            }
        });
    }

    private void registerInputListeners() {
        canvas.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (handleTransformKey(e)) {
                    render();
                    return;
                }
                if (cameraController.handleKeyPressed(e.getKeyCode())) {
                    updateProjectionLabel();
                    render();
                }
            }
        });

        canvas.addMouseMotionListener(cameraController);
        canvas.addMouseListener(cameraController);
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    pickObject(e.getPoint());
                    render();
                }
            }
        });
    }

    private boolean handleTransformKey(KeyEvent e) {
        if (selectedObject == null) {
            return false;
        }

        Mat4 current = selectedObject.getModel();
        double sign = e.isShiftDown() ? -1.0 : 1.0;

        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> selectedObject.setModel(current.mul(new Mat4Transl(0.0, TRANSLATE_STEP, 0.0)));
            case KeyEvent.VK_RIGHT -> selectedObject.setModel(current.mul(new Mat4Transl(0.0, -TRANSLATE_STEP, 0.0)));
            case KeyEvent.VK_UP -> selectedObject.setModel(current.mul(new Mat4Transl(0.0, 0.0, TRANSLATE_STEP)));
            case KeyEvent.VK_DOWN -> selectedObject.setModel(current.mul(new Mat4Transl(0.0, 0.0, -TRANSLATE_STEP)));
            case KeyEvent.VK_I -> selectedObject.setModel(current.mul(new Mat4Transl(TRANSLATE_STEP, 0.0, 0.0)));
            case KeyEvent.VK_K -> selectedObject.setModel(current.mul(new Mat4Transl(-TRANSLATE_STEP, 0.0, 0.0)));

            case KeyEvent.VK_X -> selectedObject.setModel(new Mat4RotX(sign * ROTATE_STEP).mul(current));
            case KeyEvent.VK_Y -> selectedObject.setModel(new Mat4RotY(sign * ROTATE_STEP).mul(current));
            case KeyEvent.VK_Z -> selectedObject.setModel(new Mat4RotZ(sign * ROTATE_STEP).mul(current));

            case KeyEvent.VK_U, KeyEvent.VK_PLUS, KeyEvent.VK_ADD ->
                    selectedObject.setModel(new Mat4Scale(SCALE_UP).mul(current));
            case KeyEvent.VK_J, KeyEvent.VK_MINUS, KeyEvent.VK_SUBTRACT ->
                    selectedObject.setModel(new Mat4Scale(SCALE_DOWN).mul(current));

            case KeyEvent.VK_ESCAPE -> selectedObject = null;
            default -> {
                return false;
            }
        }
        return true;
    }

    private void pickObject(Point click) {
        Mat4 viewProj = cameraController.getCamera().getViewMatrix().mul(cameraController.getProjection());
        SceneObject closest = null;
        double minDistance = PICK_THRESHOLD_PX;

        for (SceneObject obj : sceneObjects) {
            if (!toolbar.getShapeOptions().get(obj.getName()).isSelected()) {
                continue;
            }
            double dist = distanceToProjectedObject(obj, viewProj, click);
            if (dist < minDistance) {
                minDistance = dist;
                closest = obj;
            }
        }

        selectedObject = closest;
    }

    private double distanceToProjectedObject(SceneObject obj, Mat4 viewProj, Point click) {
        Mat4 mvp = obj.getModel().mul(viewProj);
        VertexBuffer vb = obj.getSolid().getVertexBuffer();
        IndexBuffer ib = obj.getSolid().getIndexBuffer();
        double best = Double.POSITIVE_INFINITY;

        for (int i = 0; i < ib.size(); i += 2) {
            Point3D p1 = vb.get(ib.get(i)).mul(mvp);
            Point3D p2 = vb.get(ib.get(i + 1)).mul(mvp);

            var clipped = LineClipper.clip(p1, p2);
            if (clipped.isEmpty()) {
                continue;
            }

            Point2D s1 = viewport.toWindow(clipped.get().start());
            Point2D s2 = viewport.toWindow(clipped.get().end());
            double dist = pointToSegmentDistance(click.x, click.y, s1.getX(), s1.getY(), s2.getX(), s2.getY());
            if (dist < best) {
                best = dist;
            }
        }
        return best;
    }

    private static double pointToSegmentDistance(double px, double py, double x1, double y1, double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lenSq = dx * dx + dy * dy;
        if (lenSq == 0.0) {
            return Math.hypot(px - x1, py - y1);
        }
        double t = ((px - x1) * dx + (py - y1) * dy) / lenSq;
        t = Math.max(0.0, Math.min(1.0, t));
        double projX = x1 + t * dx;
        double projY = y1 + t * dy;
        return Math.hypot(px - projX, py - projY);
    }

    private void render() {
        canvas.clear();
        Camera camera = cameraController.getCamera();
        Mat4 projection = cameraController.getProjection();

        if (toolbar.getArrowCheckBox().isSelected()) {
            meshRenderer.renderTransformed(arrow, camera, projection, Color.white.getRGB());
        }

        for (SceneObject obj : sceneObjects) {
            if (!toolbar.getShapeOptions().get(obj.getName()).isSelected()) {
                continue;
            }
            Color color = (obj == selectedObject) ? Color.YELLOW : obj.getDefaultColor();
            meshRenderer.renderTransformed(obj.getSolid(), obj.getModel(), camera, projection, color.getRGB());
        }

        if (toolbar.getAxesCheckBox().isSelected()) {
            meshRenderer.renderLine(new Point3D(-1.1, 0.0, 0.0), new Point3D(1.1, 0.0, 0.0), camera, projection, Color.red.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, -1.1, 0.0), new Point3D(0.0, 1.1, 0.0), camera, projection, Color.green.getRGB());
            meshRenderer.renderLine(new Point3D(0.0, 0.0, -1.1), new Point3D(0.0, 0.0, 1.1), camera, projection, Color.blue.getRGB());
        }
        canvas.repaint();
    }

    private void resetScene() {
        toolbar.getAxesCheckBox().setSelected(true);
        toolbar.getArrowCheckBox().setSelected(true);
        selectedObject = null;
        for (SceneObject obj : sceneObjects) {
            toolbar.getShapeOptions().get(obj.getName()).setSelected(true);
            obj.reset();
        }
        cameraController.reset();
        updateProjectionLabel();
        render();
    }

}