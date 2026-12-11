package javaproject;

/**
 * Agent - an airline employee who makes bookings for customers (Person 3).
 */
public class Agent extends Person {

    private String employeeCode;

    public Agent() {
        super();
        this.employeeCode = "";
    }

    public Agent(String name, String email, String phone, String employeeCode) {
        super(name, email, phone);
        this.employeeCode = employeeCode;
    }

    @Override
    public String getRole() {
        return "Booking Agent";
    }

    public String getEmployeeCode()                  { return employeeCode; }
    public void setEmployeeCode(String employeeCode) { this.employeeCode = employeeCode; }
}
