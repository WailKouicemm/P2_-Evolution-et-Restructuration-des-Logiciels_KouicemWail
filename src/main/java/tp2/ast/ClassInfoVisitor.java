package tp2.ast;

import org.eclipse.jdt.core.dom.ASTVisitor;
import org.eclipse.jdt.core.dom.FieldDeclaration;
import org.eclipse.jdt.core.dom.MethodDeclaration;
import org.eclipse.jdt.core.dom.MethodInvocation;
import org.eclipse.jdt.core.dom.TypeDeclaration;
import org.eclipse.jdt.core.dom.VariableDeclarationFragment;
import org.eclipse.jdt.core.dom.Expression;
import org.eclipse.jdt.core.dom.ITypeBinding;

public class ClassInfoVisitor extends ASTVisitor {

    @Override
    public boolean visit(TypeDeclaration node) {
        System.out.println("Class: " + node.getName());
        if (node.getSuperclassType() != null) {
            System.out.println("  Superclass: " + node.getSuperclassType());
        }
        return super.visit(node);
    }

    @Override
    public boolean visit(FieldDeclaration node) {
        for (Object o : node.fragments()) {
            VariableDeclarationFragment fragment = (VariableDeclarationFragment) o;
            String visibility = getVisibility(node.getModifiers());
            System.out.println("  Attribute: " + fragment.getName() + " (Type: " + node.getType() + ", Visibility: "
                    + visibility + ")");
        }
        return super.visit(node);
    }

    @Override
    public boolean visit(MethodDeclaration node) {
        System.out.println("  Method: " + node.getName());
        return super.visit(node);
    }

    @Override
    public boolean visit(MethodInvocation node) {
        System.out.println("    -> Method Call: " + node.getName());

        Expression expression = node.getExpression();
        if (expression != null) {
            ITypeBinding typeBinding = expression.resolveTypeBinding();
            if (typeBinding != null) {
                System.out.println("       Receiver Type: " + typeBinding.getName());
            } else {
                System.out.println("       Receiver Type: Unknown (Binding not resolved)");
            }
        } else {
            // Implicit this
            System.out.println("       Receiver Type: this (Implicit)");
        }

        return super.visit(node);
    }

    private String getVisibility(int modifiers) {
        if ((modifiers & org.eclipse.jdt.core.dom.Modifier.PUBLIC) != 0)
            return "public";
        if ((modifiers & org.eclipse.jdt.core.dom.Modifier.PROTECTED) != 0)
            return "protected";
        if ((modifiers & org.eclipse.jdt.core.dom.Modifier.PRIVATE) != 0)
            return "private";
        return "package-private";
    }
}
