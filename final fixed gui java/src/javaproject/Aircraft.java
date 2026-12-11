/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package javaproject;

/**
 *
 * @author Belal
 */
public class Aircraft {

    private String model;
    private int capacity;

    
    

    public Aircraft(String model, int capacity) {
        this.model = model;
        this.capacity = capacity;
    }

    public String getModel()  { return model; }
    public int getCapacity()  { return capacity; }
    public void setModel(String model)      { this.model = model; }
    public void setCapacity(int capacity)   { this.capacity = capacity; }

    @Override
    public String toString() {
        return model + " (" + capacity + " seats)";
    }
}
    

