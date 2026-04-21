package ui;

import model.DrawingData;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Stack;
import java.util.function.Consumer;

public class DrawingPanel extends JPanel {

    private ArrayList<Shape> shapes = new ArrayList<>();
    private ArrayList<Color> colors = new ArrayList<>();

    private Stack<Shape> undoShapes = new Stack<>();
    private Stack<Color> undoColors = new Stack<>();

    private Point lastPoint;
    private String tool = "PENCIL";
    private Color color = Color.BLACK;

    private Consumer<DrawingData> sender;

    // ===== IMAGE CLASS =====
    class ImageItem {
        BufferedImage img;
        int x, y, w, h;

        ImageItem(BufferedImage img, int x, int y, int w, int h) {
            this.img = img;
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }

        Rectangle getBounds() {
            return new Rectangle(x, y, w, h);
        }
    }

    private ArrayList<ImageItem> images = new ArrayList<>();

    private ImageItem selectedImage = null;
    private Point offset;
    private boolean resizing = false;

    public DrawingPanel(Consumer<DrawingData> sender) {
        this.sender = sender;
        setBackground(Color.WHITE);

        MouseAdapter m = new MouseAdapter() {

            public void mousePressed(MouseEvent e) {

                Point p = e.getPoint();

                for (ImageItem img : images) {
                    if (img.getBounds().contains(p)) {

                        selectedImage = img;

                        // Check resize corner
                        if (isNearCorner(img, p)) {
                            resizing = true;
                        } else {
                            offset = new Point(p.x - img.x, p.y - img.y);
                        }
                        return;
                    }
                }

                lastPoint = p;
            }

            public void mouseDragged(MouseEvent e) {

                Point p = e.getPoint();

                // ===== MOVE IMAGE =====
                if (selectedImage != null && !resizing) {
                    selectedImage.x = p.x - offset.x;
                    selectedImage.y = p.y - offset.y;
                    repaint();
                    return;
                }

                // ===== RESIZE IMAGE =====
                if (selectedImage != null && resizing) {
                    selectedImage.w = Math.max(30, p.x - selectedImage.x);
                    selectedImage.h = Math.max(30, p.y - selectedImage.y);
                    repaint();
                    return;
                }

                // ===== DRAW =====
                if (lastPoint == null) return;

                Point curr = p;

                Color drawColor = tool.equals("ERASER") ? Color.WHITE : color;

                Shape line = new java.awt.geom.Line2D.Float(lastPoint, curr);

                shapes.add(line);
                colors.add(drawColor);

                undoShapes.clear();
                undoColors.clear();

                if (sender != null) {
                    sender.accept(new DrawingData(
                            tool,
                            lastPoint.x, lastPoint.y,
                            curr.x, curr.y,
                            drawColor.getRed(),
                            drawColor.getGreen(),
                            drawColor.getBlue()
                    ));
                }

                lastPoint = curr;
                repaint();
            }

            public void mouseReleased(MouseEvent e) {
                selectedImage = null;
                resizing = false;
                lastPoint = null;
            }
        };

        addMouseListener(m);
        addMouseMotionListener(m);
    }

    // ===== ADD IMAGE =====
    public void addImage(BufferedImage img) {
        images.add(new ImageItem(img, 100, 100, 200, 200));
        repaint();
    }


    
    // ===== CORNER DETECTION =====
    private boolean isNearCorner(ImageItem img, Point p) {
        return new Rectangle(
                img.x + img.w - 15,
                img.y + img.h - 15,
                30, 30
        ).contains(p);
    }

    public void drawFromNetwork(DrawingData d) {
        shapes.add(new java.awt.geom.Line2D.Float(d.x1, d.y1, d.x2, d.y2));
        colors.add(new Color(d.r, d.g, d.b));
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;

        // Smooth drawing
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Draw lines
        for (int i = 0; i < shapes.size(); i++) {
            g2.setColor(colors.get(i));
            g2.draw(shapes.get(i));
        }

        // Draw images
        for (ImageItem img : images) {
            g2.drawImage(img.img, img.x, img.y, img.w, img.h, null);

            // border
            g2.setColor(Color.BLUE);
            g2.drawRect(img.x, img.y, img.w, img.h);
        }
    }

    // ===== UNDO =====
    public void undo() {
        if (!shapes.isEmpty()) {
            undoShapes.push(shapes.remove(shapes.size() - 1));
            undoColors.push(colors.remove(colors.size() - 1));
            repaint();
        }
    }

    // ===== REDO =====
    public void redo() {
        if (!undoShapes.isEmpty()) {
            shapes.add(undoShapes.pop());
            colors.add(undoColors.pop());
            repaint();
        }
    }

    public void clear() {
        shapes.clear();
        colors.clear();
        images.clear();
        repaint();
    }

    public void setTool(String t) { tool = t; }
    public void setColor(Color c) { color = c; }
}