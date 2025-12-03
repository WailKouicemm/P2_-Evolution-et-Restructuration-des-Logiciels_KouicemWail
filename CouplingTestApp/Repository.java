
public class Repository {
    public void save() {
        System.out.println("Saved");
    }

    public void delete() {
        Main m = new Main();
        m.start(); // Call 1 (Cycle)
    }
}
