package tp2.gui;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import org.eclipse.jdt.core.dom.CompilationUnit;

import spoon.reflect.CtModel;
import tp2.Parser;
import tp2.graph.CallGraph;
import tp2.graph.CallGraphVisitor;
import tp2.graph.CouplingAnalyzer;
import tp2.spoon.SpoonCouplingAnalyzer;
import tp2.spoon.SpoonParser;

public class StatsGUI extends JFrame {

    private JLabel pathLabel;
    private File selectedDir;
    private JTabbedPane tabbedPane;
    private JTextArea callGraphArea;
    private CouplingPanel couplingPanel;

    public StatsGUI() {
        setTitle("TP2: Coupling & Clustering Analysis");
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Top Panel: Selection
        JPanel topPanel = new JPanel();
        JButton selectButton = new JButton("Select Project Directory");
        pathLabel = new JLabel("No directory selected");
        JButton analyzeButton = new JButton("Analyze");

        topPanel.add(selectButton);
        topPanel.add(pathLabel);

        // Method Selector
        String[] methods = { "JDT", "Spoon" };
        JComboBox<String> methodSelector = new JComboBox<>(methods);
        topPanel.add(new JLabel("Analysis Method:"));
        topPanel.add(methodSelector);

        topPanel.add(analyzeButton);

        // Main Tabbed Pane
        tabbedPane = new JTabbedPane();

        // 1. Call Graph Tab
        callGraphArea = new JTextArea();
        callGraphArea.setEditable(false);
        tabbedPane.addTab("Call Graph", new JScrollPane(callGraphArea));

        // 2. Coupling & Clustering Tab
        couplingPanel = new CouplingPanel();
        tabbedPane.addTab("Coupling & Clustering", couplingPanel);

        add(topPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);

        // Actions
        selectButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setCurrentDirectory(new File(System.getProperty("user.home")));

            int result = chooser.showOpenDialog(StatsGUI.this);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedDir = chooser.getSelectedFile();
                pathLabel.setText(selectedDir.getAbsolutePath());
            }
        });

        analyzeButton.addActionListener(e -> {
            if (selectedDir == null) {
                callGraphArea.setText("Please select a directory first.");
                return;
            }

            new Thread(() -> {
                try {
                    callGraphArea.setText("Analyzing... Please wait.");
                    String selectedMethod = (String) methodSelector.getSelectedItem();
                    runAnalysis(selectedDir, selectedMethod);
                } catch (Exception ex) {
                    ex.printStackTrace();
                    SwingUtilities.invokeLater(() -> callGraphArea.setText("Error: " + ex.getMessage()));
                }
            }).start();
        });
    }

    private void runAnalysis(File dir, String method) throws IOException {
        List<File> javaFiles = Parser.listJavaFiles(dir);
        CallGraphVisitor callGraphVisitor = new CallGraphVisitor();
        String projectPath = dir.getAbsolutePath();

        // JDT Analysis
        if ("JDT".equals(method)) {
            for (File file : javaFiles) {
                CompilationUnit cu = Parser.parse(file, projectPath);
                cu.accept(callGraphVisitor);
            }
        }

        CallGraph callGraph;

        if ("Spoon".equals(method)) {
            System.out.println("Running Spoon Analysis...");
            CtModel model = SpoonParser.parse(projectPath);
            SpoonCouplingAnalyzer spoonAnalyzer = new SpoonCouplingAnalyzer();
            callGraph = spoonAnalyzer.analyze(model);
        } else {
            callGraph = callGraphVisitor.getCallGraph();
        }

        CouplingAnalyzer couplingAnalyzer = new CouplingAnalyzer(callGraph);
        couplingAnalyzer.analyze();

        // Update UI on EDT
        SwingUtilities.invokeLater(() -> updateUI(callGraph, couplingAnalyzer));
    }

    private void updateUI(CallGraph callGraph, CouplingAnalyzer couplingAnalyzer) {
        // Update Call Graph
        callGraphArea.setText(callGraph.toString());

        // Update Coupling Panel
        couplingPanel.update(couplingAnalyzer);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StatsGUI().setVisible(true);
        });
    }
}
