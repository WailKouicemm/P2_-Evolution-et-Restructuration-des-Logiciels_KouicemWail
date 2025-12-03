package tp2;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.io.FileUtils;
import org.eclipse.jdt.core.JavaCore;
import org.eclipse.jdt.core.dom.AST;
import org.eclipse.jdt.core.dom.ASTParser;
import org.eclipse.jdt.core.dom.CompilationUnit;

import tp2.graph.CallGraphVisitor;
import tp2.graph.Cluster;
import tp2.graph.ClusteringAnalyzer;
import tp2.graph.CouplingAnalyzer;

public class Parser {

    public static void main(String[] args) throws IOException {
        String projectPath = args.length > 0 ? args[0] : ".";
        File projectDir = new File(projectPath);

        if (!projectDir.exists() || !projectDir.isDirectory()) {
            System.err.println("Invalid project path: " + projectDir.getAbsolutePath());
            return;
        }

        // part : Directory Analysis
        System.out.println("\n=== Analysis ===");
        printCallGraph(projectDir);
    }

    // parseDirectory removed

    public static void printCallGraph(File dir) throws IOException {
        List<File> javaFiles = listJavaFiles(dir);
        CallGraphVisitor visitor = new CallGraphVisitor();
        String projectPath = dir.getAbsolutePath();

        for (File file : javaFiles) {
            CompilationUnit cu = parse(file, projectPath);
            cu.accept(visitor);
        }

        System.out.println(visitor.getCallGraph());

        // Part 5: Coupling Graph
        System.out.println("\n=== Part 5: Coupling Graph ===");
        CouplingAnalyzer couplingAnalyzer = new CouplingAnalyzer(visitor.getCallGraph());
        couplingAnalyzer.analyze();
        couplingAnalyzer.printCouplingGraph();

        // Part 6: Clustering
        System.out.println("\n=== Part 6: Clustering ===");
        ClusteringAnalyzer clusteringAnalyzer = new ClusteringAnalyzer(couplingAnalyzer);
        clusteringAnalyzer.performClustering();

        // Identify modules with a threshold CP (e.g., 0.1)
        double cpThreshold = 0.3;
        System.out.println("Identifying modules with CP > " + cpThreshold + "...");
        List<Cluster> modules = clusteringAnalyzer.identifyModules(cpThreshold);

        System.out.println("Found " + modules.size() + " modules:");
        for (int i = 0; i < modules.size(); i++) {
            System.out.println("Module " + (i + 1) + ": " + modules.get(i).getClasses());
        }
    }

    public static List<File> listJavaFiles(File dir) {
        List<File> javaFiles = new ArrayList<>();
        if (dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        javaFiles.addAll(listJavaFiles(file));
                    } else if (file.getName().endsWith(".java")) {
                        javaFiles.add(file);
                    }
                }
            }
        }
        return javaFiles;
    }

    public static CompilationUnit parse(File file, String projectPath) throws IOException {
        String fileContent = FileUtils.readFileToString(file, StandardCharsets.UTF_8);

        ASTParser parser = ASTParser.newParser(AST.JLS17);
        parser.setResolveBindings(true);
        parser.setKind(ASTParser.K_COMPILATION_UNIT);
        parser.setBindingsRecovery(true);

        Map options = JavaCore.getOptions();
        parser.setCompilerOptions(options);

        parser.setUnitName(file.getName());

        String[] sources = { projectPath };

        // Dynamic JRE Path Detection
        String javaHome = System.getProperty("java.home");
        String jrePath = javaHome + "/lib/jrt-fs.jar"; // For Java 9+
        File jreFile = new File(jrePath);
        if (!jreFile.exists()) {
            jrePath = javaHome + "/lib/rt.jar"; // For Java 8
        }

        String[] classpath = { jrePath };

        parser.setEnvironment(classpath, sources, new String[] { "UTF-8" }, true);
        parser.setSource(fileContent.toCharArray());

        return (CompilationUnit) parser.createAST(null);
    }
}
