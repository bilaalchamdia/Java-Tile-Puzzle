import javafx.scene.paint.Color;

public class TileColour
{
    public static Color getBackground(int value)
    {
        if (value == 2)    return Color.web("#eee4da");
        if (value == 4)    return Color.web("#ede0c8");
        if (value == 8)    return Color.web("#f2b179");
        if (value == 16)   return Color.web("#f59563");
        if (value == 32)   return Color.web("#f67c5f");
        if (value == 64)   return Color.web("#f65e3b");
        if (value == 128)  return Color.web("#edcf72");
        if (value == 256)  return Color.web("#edcc61");
        if (value == 512)  return Color.web("#edc850");
        if (value == 1024) return Color.web("#edc53f");
        if (value == 2048) return Color.web("#edc22e");
        return Color.web("#3c3a32");
    }

    public static Color getText(int value)
    {
        if (value == 2 || value == 4) return Color.web("#776e65");
        return Color.web("#f9f6f2");
    }
}