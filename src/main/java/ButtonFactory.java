import javafx.scene.control.Button;

public class ButtonFactory
{
    // Standard menu bar button
    public static Button makeMenuBtn(String label)
    {
        Button btn = new Button(label);
        String s = "-fx-background-color: transparent; -fx-border-color: #c09070; -fx-border-width: 1px;" +
                   "-fx-text-fill: #7a5c4a; -fx-font-family: 'Georgia'; -fx-font-size: 14px;" +
                   "-fx-padding: 6 16 6 16; -fx-cursor: hand;";
        String h = "-fx-background-color: #c09070; -fx-border-color: #c09070; -fx-border-width: 1px;" +
                   "-fx-text-fill: #f5e6d8; -fx-font-family: 'Georgia'; -fx-font-size: 14px;" +
                   "-fx-padding: 6 16 6 16; -fx-cursor: hand;";
        btn.setStyle(s);
        btn.setOnMouseEntered(e -> btn.setStyle(h));
        btn.setOnMouseExited(e -> btn.setStyle(s));
        return btn;
    }

    // Smaller sub-menu button
    public static Button makeSubBtn(String label)
    {
        Button btn = new Button(label);
        String s = "-fx-background-color: #e8d5c4; -fx-border-color: #c09070; -fx-border-width: 1px;" +
                   "-fx-text-fill: #7a5c4a; -fx-font-family: 'Georgia'; -fx-font-size: 13px;" +
                   "-fx-padding: 5 14 5 14; -fx-cursor: hand;";
        String h = "-fx-background-color: #c09070; -fx-border-color: #c09070; -fx-border-width: 1px;" +
                   "-fx-text-fill: #f5e6d8; -fx-font-family: 'Georgia'; -fx-font-size: 13px;" +
                   "-fx-padding: 5 14 5 14; -fx-cursor: hand;";
        btn.setStyle(s);
        btn.setOnMouseEntered(e -> btn.setStyle(h));
        btn.setOnMouseExited(e -> btn.setStyle(s));
        return btn;
    }

    // Green power-up button
    public static Button makePowerBtn(String label)
    {
        Button btn = new Button(label);
        String s = "-fx-background-color: #a0c4a0; -fx-border-color: #6a9a6a; -fx-border-width: 1px;" +
                   "-fx-text-fill: #2a4a2a; -fx-font-family: 'Georgia'; -fx-font-size: 12px;" +
                   "-fx-padding: 5 10 5 10; -fx-cursor: hand;";
        String h = "-fx-background-color: #6a9a6a; -fx-border-color: #6a9a6a; -fx-border-width: 1px;" +
                   "-fx-text-fill: #f0f8f0; -fx-font-family: 'Georgia'; -fx-font-size: 12px;" +
                   "-fx-padding: 5 10 5 10; -fx-cursor: hand;";
        btn.setStyle(s);
        btn.setOnMouseEntered(e -> btn.setStyle(h));
        btn.setOnMouseExited(e -> btn.setStyle(s));
        return btn;
    }
}