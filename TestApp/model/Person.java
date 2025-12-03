package model;

public class Person {
    protected String name;
    protected int age;
    private String address;

    public Person(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public String getName() { return name; }
    public int getAge() { return age; }
    public void setAddress(String address) { this.address = address; }
}
