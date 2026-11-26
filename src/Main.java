import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        //SwingUtilities.invokeLater(()->{new TextEditorUI().setVisible(true);});

        SwingUtilities.invokeLater(() -> new TextEditorMatisse().setVisible(true));
    }//main
}