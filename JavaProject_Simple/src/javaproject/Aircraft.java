package javaproject;

public class Aircraft {

    private String model;
    private int capacity;

    public Aircraft() {
        this("Unknown", 0);
    }

    public Aircraft(String model, int capacity) {
        this.model = model;
        this.capacity = capacity;
    }

    public String getModel()  { return model; }
    public int getCapacity()  { return capacity; }
    public void setModel(String model)    { this.model = model; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    @Override
    public String toString() {
        return model + " (" + capacity + " seats)";
    }
}
