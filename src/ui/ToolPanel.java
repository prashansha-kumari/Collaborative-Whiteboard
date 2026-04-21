package ui;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ToolPanel extends JPanel {

    public ToolPanel(DrawingPanel panel) {

        setBackground(new Color(240, 240, 240));
        setLayout(new FlowLayout(FlowLayout.LEFT, 10, 8));

        // Buttons
        JButton pencil = createButton("✏ Pencil");
        JButton eraser = createButton("🧽 Eraser");
        JButton color = createButton("🎨 Color");
        JButton clear = createButton("🧹 Clear");
        JButton upload = createButton("📷 Upload");
        JButton save = createButton("💾 Save");
     // Add buttons
        JButton undo = createButton("↩ Undo");
        JButton redo = createButton("↪ Redo");
        
        add(pencil);
        add(eraser);
        add(color);
        add(clear);
        add(undo);
        add(redo);
        add(upload);
        add(save);

        // Actions
        pencil.addActionListener(e -> panel.setTool("PENCIL"));
        eraser.addActionListener(e -> panel.setTool("ERASER"));
        undo.addActionListener(e -> panel.undo());
        redo.addActionListener(e -> panel.redo());

        color.addActionListener(e -> {
            Color c = JColorChooser.showDialog(null, "Pick Color", Color.BLACK);
            if (c != null) panel.setColor(c);
        });

        clear.addActionListener(e -> panel.clear());

        // Upload Image
        upload.addActionListener(e -> {
            JFileChooser ch = new JFileChooser();

            if (ch.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                try {
                    panel.addImage(ImageIO.read(ch.getSelectedFile()));
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(null, "Error loading image!");
                }
            }
        });

        // Save
        save.addActionListener(e -> saveBoard(panel));
    }

    // 🎨 BUTTON STYLE
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return btn;
    }

    // 💾 SAVE METHOD (IMPROVED)
    private void saveBoard(DrawingPanel panel) {
        try {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save Whiteboard");

            // Default file name with timestamp
            String time = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            chooser.setSelectedFile(new File("whiteboard_" + time + ".png"));

            if (chooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {

                File file = chooser.getSelectedFile();

                // Ensure PNG extension
                if (!file.getName().toLowerCase().endsWith(".png")) {
                    file = new File(file.getAbsolutePath() + ".png");
                }

                // Create image
                Image image = panel.createImage(panel.getWidth(), panel.getHeight());
                Graphics2D g2 = (Graphics2D) image.getGraphics();

                // Better quality
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                panel.paint(g2);
                g2.dispose();

                // Save
                ImageIO.write((java.awt.image.RenderedImage) image, "png", file);

                JOptionPane.showMessageDialog(null, "✅ Saved Successfully!");

            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null, "❌ Error saving file!");
        }
    }
}