package controller;

import transforms.Camera;
import transforms.Mat4;
import transforms.Mat4OrthoRH;
import transforms.Mat4PerspRH;
import transforms.Vec3D;
import view.Canvas;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class CameraController extends MouseAdapter {

    private Camera camera;
    private Point lastPosition;
    private boolean perspective = true;

    private final int width;
    private final int height;
    private final double near;
    private final double far;
    private final Canvas canvas;
    private final Mat4 perspProjection;
    private final Mat4 orthoProjection;
    private final Runnable onCameraChanged;

    public CameraController(Canvas canvas, Runnable onCameraChanged, double near, double far) {
        if (!Double.isFinite(near) || !Double.isFinite(far) || near <= 0.0 || far <= near) {
            throw new IllegalArgumentException("Clipping planes must satisfy 0 < near < far");
        }
        this.canvas = canvas;
        this.onCameraChanged = onCameraChanged;
        this.width = canvas.getRaster().getWidth();
        this.height = canvas.getRaster().getHeight();
        this.near = near;
        this.far = far;
        this.perspProjection = createPerspProjection(width, height, near, far);
        this.orthoProjection = createOrthoProjection(width, height, near, far);
        reset();
    }

    public boolean handleKeyPressed(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_W -> camera = camera.forward(0.1);
            case KeyEvent.VK_S -> camera = camera.backward(0.1);
            case KeyEvent.VK_A -> camera = camera.left(0.1);
            case KeyEvent.VK_D -> camera = camera.right(0.1);
            case KeyEvent.VK_Q -> camera = camera.addAzimuth(0.05);
            case KeyEvent.VK_E -> camera = camera.addAzimuth(-0.05);
            case KeyEvent.VK_SHIFT -> camera = camera.up(0.1);
            case KeyEvent.VK_CONTROL -> camera = camera.down(0.1);
            case KeyEvent.VK_P -> toggleProjection();
            default -> {
                return false;
            }
        }
        return true;
    }

    public void toggleProjection() {
        perspective = !perspective;
    }

    public void setPerspective(boolean perspective) {
        this.perspective = perspective;
    }

    public boolean isPerspective() {
        return perspective;
    }

    public void reset() {
        perspective = true;
        camera = new Camera(new Vec3D(-3.5, 0.0, 0.0), 0.0, 0.0, 1.0, true);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        lastPosition = e.getPoint();
        canvas.requestFocusInWindow();
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (lastPosition == null) {
            return;
        }

        int deltaX = e.getX() - lastPosition.x;
        int deltaY = e.getY() - lastPosition.y;
        lastPosition = e.getPoint();
        rotate(deltaX, deltaY);
        onCameraChanged.run();
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        lastPosition = null;
    }

    private void rotate(int deltaX, int deltaY) {
        camera = camera.addAzimuth(-deltaX * 0.01).addZenith(-deltaY * 0.01);
    }

    private static Mat4 createPerspProjection(int width, int height, double near, double far) {
        double aspect = (double) width / height;
        return new Mat4PerspRH(Math.toRadians(60.0), 1.0 / aspect, near, far);
    }

    private static Mat4 createOrthoProjection(int width, int height, double near, double far) {
        double aspect = (double) width / height;
        double orthoHeight = 3.5;
        return new Mat4OrthoRH(orthoHeight * aspect, orthoHeight, near, far);
    }

    /* -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= Getters -=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-= */

    public Camera getCamera() {
        return camera;
    }

    public Mat4 getProjection() {
        return perspective ? perspProjection : orthoProjection;
    }

}