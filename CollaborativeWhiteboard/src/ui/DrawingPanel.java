package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.function.Consumer;

public class DrawingPanel extends JPanel {

    private ArrayList<Shape> shapes = new ArrayList<>();
    private ArrayList<Color> colors = new ArrayList<>();

    private Stack<Shape> undoShapes = new Stack<>();
    private Stack<Color> undoColors = new Stack<>();

    private Map<String, Point> userCursors = new HashMap<>();

    private Point lastPoint;
    private String tool = "PENCIL";
    private Color color = Color.BLACK;

    private Consumer<String> sender;
    private String username;

    // ===== IMAGE =====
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

    public DrawingPanel(String username, Consumer<String> sender) {
        this.username = username;
        this.sender = sender;

        setBackground(Color.WHITE);

        MouseAdapter m = new MouseAdapter() {

            public void mousePressed(MouseEvent e) {
                Point p = e.getPoint();

                for (ImageItem img : images) {
                    if (img.getBounds().contains(p)) {
                        selectedImage = img;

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

                // Move Image
                if (selectedImage != null && !resizing) {
                    selectedImage.x = p.x - offset.x;
                    selectedImage.y = p.y - offset.y;
                    repaint();
                    return;
                }

                // Resize Image
                if (selectedImage != null && resizing) {
                    selectedImage.w = Math.max(30, p.x - selectedImage.x);
                    selectedImage.h = Math.max(30, p.y - selectedImage.y);
                    repaint();
                    return;
                }

                if (lastPoint == null) return;

                Point curr = p;

                Color drawColor = tool.equals("ERASER") ? Color.WHITE : color;

                Shape line = new java.awt.geom.Line2D.Float(lastPoint, curr);

                shapes.add(line);
                colors.add(drawColor);

                // reset redo
                undoShapes.clear();
                undoColors.clear();

                // send draw
                sender.accept("DRAW|" + lastPoint.x + "|" + lastPoint.y + "|" + curr.x + "|" + curr.y);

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

        // CURSOR SEND
        addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                sender.accept("CURSOR|" + username + "|" + e.getX() + "|" + e.getY());
            }
        });
    }

    public void addImage(BufferedImage img) {
        images.add(new ImageItem(img, 100, 100, 200, 200));
        repaint();
    }

    private boolean isNearCorner(ImageItem img, Point p) {
        return new Rectangle(img.x + img.w - 15, img.y + img.h - 15, 30, 30).contains(p);
    }

    public void drawFromNetwork(int x1, int y1, int x2, int y2) {
        shapes.add(new java.awt.geom.Line2D.Float(x1, y1, x2, y2));
        colors.add(Color.BLACK);
        repaint();
    }

    public void updateCursor(String user, int x, int y) {
        userCursors.put(user, new Point(x, y));
        repaint();
    }

    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Draw shapes
        for (int i = 0; i < shapes.size(); i++) {
            g2.setColor(colors.get(i));
            g2.draw(shapes.get(i));
        }

        // Draw images
        for (ImageItem img : images) {
            g2.drawImage(img.img, img.x, img.y, img.w, img.h, null);
            g2.setColor(Color.BLUE);
            g2.drawRect(img.x, img.y, img.w, img.h);
        }

        // Draw cursors
        for (Map.Entry<String, Point> entry : userCursors.entrySet()) {
            g2.setColor(Color.RED);
            g2.fillOval(entry.getValue().x, entry.getValue().y, 8, 8);

            g2.setColor(Color.BLACK);
            g2.drawString(entry.getKey(), entry.getValue().x + 10, entry.getValue().y);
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

    // ===== CLEAR =====
    public void clear() {
        shapes.clear();
        colors.clear();
        images.clear();
        repaint();
    }

    public void setTool(String t) { tool = t; }
    public void setColor(Color c) { color = c; }
}