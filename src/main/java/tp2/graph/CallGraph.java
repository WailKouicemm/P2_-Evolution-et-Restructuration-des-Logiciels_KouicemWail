package tp2.graph;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

public class CallGraph {
    // Key: Caller, Value: Map of Callee -> Count
    private Map<String, Map<String, Integer>> invocations = new TreeMap<>();

    public void addMethod(String method) {
        if (!invocations.containsKey(method)) {
            invocations.put(method, new TreeMap<>());
        }
    }

    public void addInvocation(String caller, String callee) {
        addMethod(caller);
        addMethod(callee);
        Map<String, Integer> callees = invocations.get(caller);
        callees.put(callee, callees.getOrDefault(callee, 0) + 1);
    }

    public Map<String, Map<String, Integer>> getInvocations() {
        return invocations;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (String caller : invocations.keySet()) {
            Map<String, Integer> callees = invocations.get(caller);
            if (!callees.isEmpty()) {
                sb.append(caller).append(" calls:\n");
                for (Map.Entry<String, Integer> entry : callees.entrySet()) {
                    sb.append("  -> ").append(entry.getKey())
                            .append(" (").append(entry.getValue()).append(" times)\n");
                }
            }
        }
        return sb.toString();
    }
}
