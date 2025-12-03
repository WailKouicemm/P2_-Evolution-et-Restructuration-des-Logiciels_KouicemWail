package tp2.spoon;

import spoon.reflect.CtModel;
import spoon.reflect.code.CtInvocation;
import spoon.reflect.declaration.CtMethod;
import spoon.reflect.declaration.CtType;
import spoon.reflect.visitor.CtScanner;
import tp2.graph.CallGraph;

public class SpoonCouplingAnalyzer extends CtScanner {
    private CallGraph callGraph;

    public SpoonCouplingAnalyzer() {
        this.callGraph = new CallGraph();
    }

    public CallGraph analyze(CtModel model) {
        model.getRootPackage().accept(this);
        return callGraph;
    }

    @Override
    public <T> void visitCtInvocation(CtInvocation<T> invocation) {
        super.visitCtInvocation(invocation);

        try {
            // Get caller
            CtMethod<?> callerMethod = invocation.getParent(CtMethod.class);
            if (callerMethod == null)
                return; // Call not in a method (e.g. field init)

            CtType<?> callerType = callerMethod.getDeclaringType();
            String callerName = callerType.getQualifiedName() + "." + callerMethod.getSimpleName();

            // Get callee
            if (invocation.getExecutable() != null && invocation.getExecutable().getDeclaringType() != null) {
                String calleeName = invocation.getExecutable().getDeclaringType().getQualifiedName() + "."
                        + invocation.getExecutable().getSimpleName();

                callGraph.addInvocation(callerName, calleeName);
            }
        } catch (Exception e) {
            // Ignore unresolved references in partial analysis
        }
    }

    public static void main(String[] args) {
        String projectPath = "/home/wailk/Desktop/TP-Analyse Statistique/TP2/CouplingTestApp";
        System.out.println("Testing Spoon Analysis on: " + projectPath);

        CtModel model = SpoonParser.parse(projectPath);
        SpoonCouplingAnalyzer analyzer = new SpoonCouplingAnalyzer();
        CallGraph callGraph = analyzer.analyze(model);

        System.out.println("Call Graph:");
        System.out.println(callGraph);

        tp2.graph.CouplingAnalyzer couplingAnalyzer = new tp2.graph.CouplingAnalyzer(callGraph);
        couplingAnalyzer.analyze();
        couplingAnalyzer.printCouplingGraph();
    }
}
