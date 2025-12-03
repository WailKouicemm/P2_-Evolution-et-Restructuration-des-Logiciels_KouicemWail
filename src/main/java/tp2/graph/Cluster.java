package tp2.graph;

import java.util.HashSet;
import java.util.Set;

public class Cluster {
    private Set<String> classes;
    private Cluster left;
    private Cluster right;
    private double couplingScore;

    public Cluster(String className) {
        this.classes = new HashSet<>();
        this.classes.add(className);
        this.left = null;
        this.right = null;
        this.couplingScore = 0.0;
    }

    public Cluster(Cluster left, Cluster right, double couplingScore) {
        this.classes = new HashSet<>();
        this.classes.addAll(left.getClasses());
        this.classes.addAll(right.getClasses());
        this.left = left;
        this.right = right;
        this.couplingScore = couplingScore;
    }

    public Set<String> getClasses() {
        return classes;
    }

    public Cluster getLeft() {
        return left;
    }

    public Cluster getRight() {
        return right;
    }
    
    public double getCouplingScore() {
        return couplingScore;
    }
    
    public boolean isLeaf() {
        return left == null && right == null;
    }

    @Override
    public String toString() {
        return classes.toString();
    }
}
