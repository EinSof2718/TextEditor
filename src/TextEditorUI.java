import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.*;

public class TextEditorUI extends JFrame
{
    private JTextArea textArea;
    private JFileChooser fileChooser;

    public TextEditorUI()
    {
        setTitle("This is testing branch editor UI");
        setSize(600,400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        textArea = new JTextArea();
        fileChooser = new JFileChooser();

        JScrollPane scrollPane = new JScrollPane(textArea);
        add(scrollPane, BorderLayout.CENTER);

        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");

        JMenuItem newItem = new JMenuItem("New");
        JMenuItem openItem = new JMenuItem("Open");
        JMenuItem saveItem = new JMenuItem("Save");
        JMenuItem exitItem = new JMenuItem("Exit");
        JMenuItem saveAsItem = new JMenuItem("Save as");

        newItem.addActionListener(e->textArea.setText(""));
        openItem.addActionListener(e->openFile());
        saveItem.addActionListener(e->saveFile());
        exitItem.addActionListener(e->System.exit(0));
        saveAsItem.addActionListener(e->saveAsFile());

        fileMenu.add(newItem);
        fileMenu.add(openItem);
        fileMenu.add(saveItem);
        fileMenu.add(saveAsItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        menuBar.add(fileMenu);

        setJMenuBar(menuBar);
    }//TextEditorUI

    private void openFile()
    {
        int returnValue = fileChooser.showOpenDialog(this);
        if(returnValue==JFileChooser.APPROVE_OPTION)
        {
            File selectedFile = fileChooser.getSelectedFile();
            try(BufferedReader reader = new BufferedReader(new FileReader(selectedFile)))
            {
                textArea.read(reader,null);
            }
            catch(IOException ex)
            {
                JOptionPane.showMessageDialog(this, "Error reading file", "Error", JOptionPane.ERROR_MESSAGE);
            }//try-catch
        }//if
    }//openFile

    private void saveFile()
    {
        int returnValue = fileChooser.showSaveDialog(this);
        if(returnValue==JFileChooser.APPROVE_OPTION)
        {
            File selectedFile = fileChooser.getSelectedFile();
            try(BufferedWriter writer = new BufferedWriter(new FileWriter(selectedFile)))
            {
                textArea.write(writer);
            }
            catch(IOException ex)
            {
                JOptionPane.showMessageDialog(this, "Error saving file", "Error", JOptionPane.ERROR_MESSAGE);
            }//try-catch
        }//if
    }//saveFile

    private void saveAsFile()
    {
        fileChooser.setDialogTitle("Save as");
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Text Files (*.txt)", "txt");
        fileChooser.setFileFilter(filter);

        int returnValue = fileChooser.showSaveDialog(this);

        if(returnValue==JFileChooser.APPROVE_OPTION)
        {
            File fileName = fileChooser.getSelectedFile();
            String filePath = fileName.getAbsolutePath();

            if(!filePath.toLowerCase().endsWith(".txt"))
                fileName = new File(fileName + ".txt");

            try(BufferedWriter writer = new BufferedWriter(new FileWriter(fileName)))
            {
                textArea.write(writer);
                JOptionPane.showMessageDialog(this, "File saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
            catch(IOException e)
            {
                JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }//try-catch
        }//if
    }//saveAsFile
}//TextEditorUI