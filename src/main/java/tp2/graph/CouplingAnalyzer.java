package tp2.graph;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class CouplingAnalyzer {
    private CallGraph callGraph;
    private Map<String, Map<String, Integer>> classCoupling = new HashMap<>();
    private int totalRelations = 0;

    public CouplingAnalyzer(CallGraph callGraph) {
        this.callGraph = callGraph;
    }

    public void analyze() {
        Map<String, Map<String, Integer>> methodInvocations = callGraph.getInvocations();

        // 1. Aggregate method calls into class-to-class calls
        for (String callerMethod : methodInvocations.keySet()) {
            String callerClass = getClassName(callerMethod);
            Map<String, Integer> callees = methodInvocations.get(callerMethod);

            for (Map.Entry<String, Integer> entry : callees.entrySet()) {
                String calleeMethod = entry.getKey();
                String calleeClass = getClassName(calleeMethod);
                int count = entry.getValue();

                // Ignore self-loops (calls within the same class)
                if (!callerClass.equals(calleeClass)) {
                    addClassRelation(callerClass, calleeClass, count);
                    totalRelations += count;
                }
            }
        }
    }

    private void addClassRelation(String classA, String classB, int count) {
        classCoupling.putIfAbsent(classA, new HashMap<>());
        Map<String, Integer> relations = classCoupling.get(classA);
        relations.put(classB, relations.getOrDefault(classB, 0) + count);
    }

    private String getClassName(String methodSignature) {
        // Assumes methodSignature is "Package.Class.method"
        int lastDotIndex = methodSignature.lastIndexOf('.');
        if (lastDotIndex != -1) {
            return methodSignature.substring(0, lastDotIndex);
        }
        return methodSignature; // Fallback
    }

    public double calculateCoupling(String classA, String classB) {
        if (totalRelations == 0)
            return 0.0;

        int relationsAB = getRelationCount(classA, classB);
        int relationsBA = getRelationCount(classB, classA);

        return (double) (relationsAB + relationsBA) / totalRelations;
    }

    private int getRelationCount(String source, String target) {
        if (classCoupling.containsKey(source) && classCoupling.get(source).containsKey(target)) {
            return classCoupling.get(source).get(target);
        }
        return 0;
    }

    public void printCouplingGraph() {
        System.out.println("Total inter-class relations: " + totalRelations);
        System.out.println("Coupling Graph (Weighted):");

        Set<String> classes = new TreeSet<>(classCoupling.keySet());

        for (String classA : classes) {
            Map<String, Integer> targets = classCoupling.get(classA);
            for (String classB : targets.keySet()) {
                double metric = calculateCoupling(classA, classB);
                System.out.printf("  %s -> %s : %.4f (Calls: %d)\n", classA, classB, metric, targets.get(classB));
            }
        }
    }

    public Set<String> getClasses() {
        return classCoupling.keySet();
    }
}
