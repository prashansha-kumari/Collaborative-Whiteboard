package model;

public class DrawingData {

    public String tool;
    public int x1, y1, x2, y2;
    public int r, g, b;

    public DrawingData(String tool, int x1, int y1, int x2, int y2, int r, int g, int b) {
        this.tool = tool;
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
        this.r = r;
        this.g = g;
        this.b = b;
    }

    public String serialize() {
        return "DRAW|" + tool + "|" + x1 + "|" + y1 + "|" + x2 + "|" + y2 + "|" + r + "|" + g + "|" + b;
    }

    public static DrawingData deserialize(String msg) {
        try {
            String[] p = msg.split("\\|");

            return new DrawingData(
                    p[1],
                    Integer.parseInt(p[2]),
                    Integer.parseInt(p[3]),
                    Integer.parseInt(p[4]),
                    Integer.parseInt(p[5]),
                    Integer.parseInt(p[6]),
                    Integer.parseInt(p[7]),
                    Integer.parseInt(p[8])
            );
        } catch (Exception e) {
            return null;
        }
    }
    public static String cursorData(String user, int x, int y) {
        return "CURSOR|" + user + "|" + x + "|" + y;
    }
}