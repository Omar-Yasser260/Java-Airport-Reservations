package javaproject;

/**
 * Person - abstract superclass of Passenger and Agent (Person 3).
 * The id is given automatically using a static counter.
 */
public abstract class Person {

    private static int nextId = 1;

    private int id;
    private String name;
    private String email;
    private String phone;

    public Person() {
        this("Unknown", "", "");
    }

    public Person(String name, String email, String phone) {
        this.id = nextId;
        nextId++;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    public abstract String getRole();

    public void displayInfo() {
        System.out.println(getRole() + " #" + id + ": " + name
                + " (" + email + ", " + phone + ")");
    }

    public int getId()        { return id; }
    public String getName()   { return name; }
    public String getEmail()  { return email; }
    public String getPhone()  { return phone; }

    public void setName(String name)   { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
}
