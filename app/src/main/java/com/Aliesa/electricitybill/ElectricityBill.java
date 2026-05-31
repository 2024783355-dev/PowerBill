package com.Aliesa.electricitybill;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "electricity_bills")
public class ElectricityBill {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String month;
    private int unitsUsed;
    private double totalCharges;
    private double rebatePercent;
    private double finalCost;

    // Constructor
    public ElectricityBill(String month, int unitsUsed, double totalCharges,
                           double rebatePercent, double finalCost) {
        this.month = month;
        this.unitsUsed = unitsUsed;
        this.totalCharges = totalCharges;
        this.rebatePercent = rebatePercent;
        this.finalCost = finalCost;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }

    public int getUnitsUsed() { return unitsUsed; }
    public void setUnitsUsed(int unitsUsed) { this.unitsUsed = unitsUsed; }

    public double getTotalCharges() { return totalCharges; }
    public void setTotalCharges(double totalCharges) { this.totalCharges = totalCharges; }

    public double getRebatePercent() { return rebatePercent; }
    public void setRebatePercent(double rebatePercent) { this.rebatePercent = rebatePercent; }

    public double getFinalCost() { return finalCost; }
    public void setFinalCost(double finalCost) { this.finalCost = finalCost; }
}