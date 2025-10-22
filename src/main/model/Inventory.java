package model;

import org.json.JSONObject;
import persistence.Writable;

public final class Inventory implements Writable {
    private int fuelUnits;
    private int torchCount;

    // EFFECTS: constructs an empty inventory (0 fuel, 0 torches)
    public Inventory() {
        this.fuelUnits = fuelUnits;
        this.torchCount = torchCount;
    }

    // MODIFIES: this
    // EFFECTS: increases fuel by max(0, amount)
    public void addFuel(int amount) {
        if (amount > 0) { 
            fuelUnits += amount;
        }
    }

    // REQUIRES: amount >= 0
    // MODIFIES: this
    // EFFECTS: if fuelUnits >= amount, subtracts it and returns true; 
    //          else returns false and no change.
    public boolean useFuel(int amount) {
        if (amount < 0) {
            return false;
        }
        if (fuelUnits >= amount) {
            fuelUnits -= amount;
            return true;
        }
        return false;
    }

    // MODIFIES: this
    // EFFECTS: increase torch count by max(0, amount)
    public void addTorch(int amount) {
        if (amount > 0) {
            torchCount += amount;
        }
    }

    // MODIFIES: this
    // EFFECTS: if torchCount >= 1, decrements and return true; else false.
    public boolean useTorch() {
        if (torchCount >= 1) {
            torchCount--;
            return true;
        }
        return false;
    }

    //EFFECTS: returns current fuel units 
    public int getFuelUnits() {
        return fuelUnits;
    }

    //EFFECTS; returns current torch count
    public int getTorchCount() {
        return torchCount;
    }

    /** EFFECTS: returns JSON: { fuel, torches } */
    @Override
    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("fuel", fuelUnits);
        o.put("torches", torchCount);
        return o;
    }
}
