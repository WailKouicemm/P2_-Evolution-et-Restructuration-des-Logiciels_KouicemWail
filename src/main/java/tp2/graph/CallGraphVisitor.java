package tp2.graph;

import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.IMethodBinding;
import org.eclipse.jdt.core.dom.ITypeBinding;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.MethodInvocation;
import org.eclipse.jdt.core.dom.TypeDeclaration;

public class CallGraphVisitor extends ASTVisitor {

    private CallGraph callGraph = new CallGraph();
    private String currentMethod = null;
    private String currentClass = null;

    @Override
    public boolean visit(TypeDeclaration node) {
        currentClass = node.getName().getFullyQualifiedName();
        return super.visit(node);
    }

    @Override
    public boolean visit(MethodDeclaration node) {
        currentMethod = currentClass + "." + node.getName().getIdentifier();
        callGraph.addMethod(currentMethod);
        return super.visit(node);
    }

    @Override
    public boolean visit(MethodInvocation node) {
        if (currentMethod != null) {
            IMethodBinding binding = node.resolveMethodBinding();
            if (binding != null) {
                ITypeBinding type = binding.getDeclaringClass();
                if (type != null) {
                    String calleeClass = type.getQualifiedName();
                    String calleeMethod = binding.getName();
                    String callee = calleeClass + "." + calleeMethod;
                    callGraph.addInvocation(currentMethod, callee);
                }
            } else {
                // Fallback if binding fails (e.g. library calls without source/classpath)
                String callee = "Unknown." + node.getName().getIdentifier();
                callGraph.addInvocation(currentMethod, callee);
            }
        }
        return super.visit(node);
    }

    public CallGraph getCallGraph() {
        return callGraph;
    }
}
