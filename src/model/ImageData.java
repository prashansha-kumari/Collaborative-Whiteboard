package model;

/**
 * Image data for network transfer
 */
public class ImageData {

    public String base64;
    public int x, y, width, height;

    public ImageData(String base64, int x, int y, int width, int height) {
        this.base64 = base64;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public String serialize() {
        return "IMAGE|" + x + "|" + y + "|" + width + "|" + height + "|" + base64;
    }

    public static ImageData deserialize(String msg) {
        try {
            String[] parts = msg.split("\\|", 6);

            return new ImageData(
                    parts[5],
                    Integer.parseInt(parts[1]),
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3]),
                    Integer.parseInt(parts[4])
            );
        } catch (Exception e) {
            return null;
        }
    }
}