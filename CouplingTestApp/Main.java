

public class Main {
    public void start() {
        Service s = new Service();
        s.process(); // Call 1
        s.process(); // Call 2
    }
}
