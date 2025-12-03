
public class Service {
    public void process() {
        Repository r = new Repository();
        r.save(); // Call 1
        r.save(); // Call 2
        r.delete(); // Call 3
    }
}
