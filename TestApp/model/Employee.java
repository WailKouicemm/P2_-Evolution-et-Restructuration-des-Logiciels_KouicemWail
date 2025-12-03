package model;

public class Employee extends Person {
    private double salary;
    private String department;

    public Employee(String name, int age, double salary) {
        super(name, age);
        this.salary = salary;
    }

    public void work() {
        System.out.println("Working...");
    }

    public double getSalary() {
        return salary;
    }
}
