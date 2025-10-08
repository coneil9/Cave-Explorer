package model;

public final class Inventory {
    private int fuelUnits;
    private int torchCount;

    // EFFECTS: constructs an empty inventory (0 fuel, 0 torches)
    public Inventory() {
        // stub
    }

    // MODIFIES: this
    // EFFECTS: increases fuel by max(0, amount)
    public void addFuel(int amount){
        // stub
    }

    // REQUIRES: amount >= 0
    // MODIFIES: this
    // EFFECTS: if fuelUnits >= amount, subtracts it and returns true; 
    //          else returns false and no change.
    public boolean useFuel(int amount){
        return false;
    }

    // MODIFIES: this
    // EFFECTS: increase torch count by max(0, amount)
    public void addTorch(int amount){
        // stub
    }

    // MODIFIES: this
    // EFFECTS: if torchCount >= 1, decrements and return true; else false.
    public boolean useTorch(){
        return false;
    }

    //EFFECTS: returns current fuel units 
    public int getFuelUnits(){
        return fuelUnits;
    }

    //EFFECTS; returns current torch count
    public int getTorchCount(){
        return torchCount;
    }
}
