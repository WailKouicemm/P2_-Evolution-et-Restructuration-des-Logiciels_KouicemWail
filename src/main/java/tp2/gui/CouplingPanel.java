package tp2.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import tp2.graph.Cluster;
import tp2.graph.ClusteringAnalyzer;
import tp2.graph.CouplingAnalyzer;

public class CouplingPanel extends JPanel {

    private JTextArea couplingGraphArea;
    private JTextArea modulesArea;
    private JTextField thresholdField;
    private JButton clusterButton;
    private CouplingAnalyzer currentAnalyzer;

    public CouplingPanel() {
        setLayout(new BorderLayout());

        // Top: Coupling Graph
        couplingGraphArea = new JTextArea();
        couplingGraphArea.setEditable(false);
        JPanel graphPanel = new JPanel(new BorderLayout());
        graphPanel.add(new JLabel("Weighted Coupling Graph:"), BorderLayout.NORTH);
        graphPanel.add(new JScrollPane(couplingGraphArea), BorderLayout.CENTER);

        // Bottom: Clustering
        JPanel clusteringPanel = new JPanel(new BorderLayout());

        // Controls
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controlsPanel.add(new JLabel("CP Threshold:"));
        thresholdField = new JTextField("0.1", 5);
        controlsPanel.add(thresholdField);
        clusterButton = new JButton("Identify Modules");
        controlsPanel.add(clusterButton);

        clusteringPanel.add(controlsPanel, BorderLayout.NORTH);

        modulesArea = new JTextArea();
        modulesArea.setEditable(false);
        clusteringPanel.add(new JScrollPane(modulesArea), BorderLayout.CENTER);

        // Split Pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, graphPanel, clusteringPanel);
        splitPane.setResizeWeight(0.5);
        add(splitPane, BorderLayout.CENTER);

        // Action
        clusterButton.addActionListener(e -> performClustering());
    }

    public void update(CouplingAnalyzer analyzer) {
        this.currentAnalyzer = analyzer;

        // Capture output of printCouplingGraph
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream ps = new PrintStream(baos);
        PrintStream oldOut = System.out;
        System.setOut(ps);

        analyzer.printCouplingGraph();

        System.setOut(oldOut);
        couplingGraphArea.setText(baos.toString());

        // Clear modules
        modulesArea.setText("");
    }

    private void performClustering() {
        if (currentAnalyzer == null)
            return;

        try {
            double threshold = Double.parseDouble(thresholdField.getText());

            ClusteringAnalyzer clusteringAnalyzer = new ClusteringAnalyzer(currentAnalyzer);
            clusteringAnalyzer.performClustering();
            List<Cluster> modules = clusteringAnalyzer.identifyModules(threshold);

            StringBuilder sb = new StringBuilder();
            sb.append("Identified ").append(modules.size()).append(" modules (CP > ").append(threshold)
                    .append("):\n\n");

            for (int i = 0; i < modules.size(); i++) {
                sb.append("Module ").append(i + 1).append(":\n");
                sb.append(modules.get(i).getClasses()).append("\n\n");
            }

            modulesArea.setText(sb.toString());

        } catch (NumberFormatException e) {
            modulesArea.setText("Invalid threshold value.");
        } catch (Exception e) {
            modulesArea.setText("Error during clustering: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
