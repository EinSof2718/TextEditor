import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.undo.UndoManager;

import static javax.swing.KeyStroke.getKeyStroke;


public class TextEditorMatisse extends JFrame {

    private JTextArea txtArea;
    private JScrollPane jScrollPane;
    private JPanel statusBarPanel;
    private JLabel lblCounts;
    private JMenu menuFile;
    private JMenuBar jMenuBar;
    private JMenu menuEdit;
    private JMenuItem menuItemSetTheme;

    private File currentFile = null;
    private boolean modified = false;
    private boolean isDarkMode = false;
    private final UndoManager undoManager = new UndoManager();

    public TextEditorMatisse() {
        initComponents();
        updateWindowTitle();
        updateCounts();
    }//TextEditorMatisse

    private void initComponents() {
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                formWindowClosing(e);
            }
        });

        txtArea = new JTextArea();
        txtArea.setLineWrap(true);
        txtArea.setWrapStyleWord(true);

        jScrollPane = new JScrollPane(txtArea);

        statusBarPanel = new JPanel();
        lblCounts = new JLabel("Words: 0 | Characters: 0");
        statusBarPanel.add(lblCounts);

        setLayout(new BorderLayout());
        add(jScrollPane, BorderLayout.CENTER);
        add(statusBarPanel, BorderLayout.SOUTH);

        buildMenu();

        txtArea.getDocument().addUndoableEditListener(e->undoManager.addEdit(e.getEdit()));
        txtArea.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                documentChanged();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                documentChanged();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                documentChanged();
            }
        });

        setSize(640,440);
        setLocationRelativeTo(null);
    }//initComponents

    private void documentChanged() {
        modified = true;
        updateCounts();
        updateWindowTitle();
    }//documentChanged

    private void buildMenu() {

        jMenuBar = new JMenuBar();

        menuFile = new JMenu("Files");
        addItem(menuFile, "New", KeyEvent.VK_N, e->menuNewActionPerformed());
        addItem(menuFile, "Open", KeyEvent.VK_O, e->menuOpenActionPerformed());
        addItem(menuFile, "Save", KeyEvent.VK_S, e->menuSaveActionPerformed());
        addItem(menuFile, "Save as", 0, e->menuSaveAsActionPerformed());
        menuFile.addSeparator();
        addItem(menuFile, "Exit", 0, e->formWindowClosing(null));



        menuEdit = new JMenu("Edit");
        addItem(menuEdit, "Undo", KeyEvent.VK_Z, e->{
            if(undoManager.canUndo())
                undoManager.undo();
        });
        addItem(menuEdit, "Redo", KeyEvent.VK_Y, e->{
            if(undoManager.canRedo())
                undoManager.redo();
        });

        menuFile.addSeparator();

        addItem(menuEdit, "Cut", KeyEvent.VK_X, e->txtArea.cut());
        addItem(menuEdit, "Copy", KeyEvent.VK_C, e->txtArea.copy());
        addItem(menuEdit, "Paste", KeyEvent.VK_V, e->txtArea.paste());
        addItem(menuEdit, "Clear All", KeyEvent.VK_DELETE, e->txtArea.setText(""));

        menuFile.addSeparator();

        menuItemSetTheme = addItem(menuEdit, "Set dark theme", KeyEvent.VK_T, e->menuItemSetThemeActionPerformed());

        jMenuBar.add(menuFile);
        jMenuBar.add(menuEdit);
        setJMenuBar(jMenuBar);
    }//buildMenu

    private void menuItemSetThemeActionPerformed() {
        isDarkMode = !isDarkMode;
        menuItemSetTheme.setText(isDarkMode ? "Set Light Theme" : "Set Dark Theme");
        applyTheme();
    }//menuItemSetThemeActionPerformed

    private void applyTheme()
    {
        Color bg = isDarkMode ? new Color(43, 43, 43) : Color.WHITE;
        Color fg = isDarkMode ? new Color(187, 187, 187) : Color.BLACK;
        Color caret = isDarkMode ? Color.WHITE : Color.BLACK;

        txtArea.setBackground(bg);
        txtArea.setForeground(fg);
        txtArea.setCaretColor(caret);
        jScrollPane.setBackground(bg);
        jScrollPane.getViewport().setBackground(bg);
        statusBarPanel.setForeground(fg);

        jMenuBar.setOpaque(true);
        jMenuBar.setBackground(bg);
        jMenuBar.setForeground(fg);

        for(JMenu menu: new JMenu[]{menuFile, menuEdit})
            colorMenu(menu, bg, fg);

        repaint();
    }//applyTheme

    private void colorMenu(JMenu menu, Color bg, Color fg) {
        menu.setOpaque(true);
        menu.setBackground(bg);
        menu.setForeground(fg);
        menu.getPopupMenu().setBackground(bg);

        for(Component c : menu.getMenuComponents())
        {
            c.setBackground(bg);
            c.setForeground(fg);
            if(c instanceof JMenuItem)
                ((JMenuItem) c).setOpaque(true);
        }//for
    }//colorMenu

    private void formWindowClosing(Object o) {
        if(confirmDiscardOrSave())
            System.exit(0);
    }//formWindowClosing

    private boolean confirmDiscardOrSave() {
        if(!modified)
            return true;

        int response = JOptionPane.showConfirmDialog(this, "You have unsaved changes. Do you want to save them?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if(response==JOptionPane.YES_OPTION)
        {
            menuSaveActionPerformed();
            return !modified;
        }//if

        return response == JOptionPane.NO_OPTION;
    }//confirmDiscardOrSave

    private void menuSaveAsActionPerformed() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save as");
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files (*.txt)", "txt"));

        if(chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File fileToSave = chooser.getSelectedFile();
        if(!fileToSave.getAbsolutePath().toLowerCase().endsWith(".txt"))
            fileToSave = new File(fileToSave.getAbsolutePath() + ".txt");

        if(fileToSave.exists())
        {
            int response = JOptionPane.showConfirmDialog(this, "The file '" + fileToSave.getName() + "' already exists.\nDo you want to replace it?", "Confirm Overwrite", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if(response!=JOptionPane.YES_OPTION)
                return;
        }//if

        if(executeSave(fileToSave))
        {
            currentFile = fileToSave;
            updateWindowTitle();
        }//if
    }//menuSaveAsActionPerformed

    private boolean executeSave(File fileToSave) {
        try(BufferedWriter writer = new BufferedWriter(new FileWriter(fileToSave)))
        {
            txtArea.write(writer);
        }
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(),"Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }//try-catch

        modified = false;
        updateWindowTitle();
        return true;
    }//executeSave

    private void menuSaveActionPerformed() {
        if(currentFile==null)
            menuSaveAsActionPerformed();
        else executeSave(currentFile);
    }//menuSaveActionPerformed

    private void menuOpenActionPerformed() {
        if(!confirmDiscardOrSave())
            return;

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Open text file");
        chooser.setFileFilter(new FileNameExtensionFilter("Text Files(*.txt)", "txt"));
        if(chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION)
            return;

        File file = chooser.getSelectedFile();
        StringBuilder content = new StringBuilder();
        try(BufferedReader reader = new BufferedReader(new FileReader(file)))
        {
            String line;
            while((line=reader.readLine())!=null)
                content.append(line).append("\n");
        }
        catch (Exception e)
        {
            JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }//try-catch

        resetDocument(content.toString(), file);
    }//menuOpenActionPerformed

    private void resetDocument(String text, File file)
    {
        txtArea.setText(text);
        txtArea.setCaretPosition(0);
        currentFile = file;
        modified = false;
        undoManager.discardAllEdits();
        updateCounts();
        updateWindowTitle();
    }//resetDocument

    private void menuNewActionPerformed() {
        if(confirmDiscardOrSave())
            resetDocument("", null);
    }//menuNewActionPerformed

    private JMenuItem addItem(JMenu menu, String name, int keyCode, java.awt.event.ActionListener action)
    {
        JMenuItem item = new JMenuItem(name);
        if(keyCode!=0)
            item.setAccelerator(KeyStroke.getKeyStroke(keyCode, InputEvent.CTRL_DOWN_MASK));

        item.addActionListener(action);
        menu.add(item);
        return item;

    }//addItem

    private void updateWindowTitle() {
        String name = (currentFile==null) ? "Untitled" : currentFile.getName();
        setTitle("Text Editor" + " - " + name + (modified ? "*" : ""));

    }//updateWindowTitle


    private void updateCounts() {
        String text = txtArea.getText();
        String trimmed = text.trim();
        int words = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
        lblCounts.setText("Words: " + words + " | Characters: " + text.length());
    }//updateCounts

}
