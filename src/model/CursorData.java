package model;

/**
 * Cursor position data
 */
public class CursorData {

    public String username;
    public int x, y;

    public CursorData(String username, int x, int y) {
        this.username = username;
        this.x = x;
        this.y = y;
    }

    public String serialize() {
        return "CURSOR|" + username + "|" + x + "|" + y;
    }

    public static CursorData deserialize(String msg) {
        try {
            String[] parts = msg.split("\\|");

            return new CursorData(
                    parts[1],
                    Integer.parseInt(parts[2]),
                    Integer.parseInt(parts[3])
            );
        } catch (Exception e) {
            return null;
        }
    }
}