package tp2.spoon;

import spoon.Launcher;
import spoon.reflect.CtModel;

public class SpoonParser {
    
    public static CtModel parse(String projectPath) {
        Launcher launcher = new Launcher();
        launcher.addInputResource(projectPath);
        launcher.getEnvironment().setAutoImports(true);
        launcher.getEnvironment().setNoClasspath(true); // Analyze without full classpath if needed
        launcher.buildModel();
        return launcher.getModel();
    }
}
