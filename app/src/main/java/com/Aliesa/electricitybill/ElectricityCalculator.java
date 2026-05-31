package com.Aliesa.electricitybill;

public class ElectricityCalculator {

    public static double calculateTotalCharges(int unitsUsed) {
        double total = 0;

        if (unitsUsed <= 200) {
            total = unitsUsed * 0.218;
        } else if (unitsUsed <= 300) {
            total = 200 * 0.218 + (unitsUsed - 200) * 0.334;
        } else if (unitsUsed <= 600) {
            total = 200 * 0.218 + 100 * 0.334 + (unitsUsed - 300) * 0.516;
        } else {
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (unitsUsed - 600) * 0.546;
        }

        return total;
    }

    public static double calculateFinalCost(double totalCharges, double rebatePercent) {
        double rebate = totalCharges * (rebatePercent / 100);
        return totalCharges - rebate;
    }
}