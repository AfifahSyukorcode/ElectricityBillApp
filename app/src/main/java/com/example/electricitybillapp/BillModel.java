package com.example.electricitybillapp;

public class BillModel {
    private int id;
    private String month;
    private int unit;
    private int rebate;
    private double totalCharges;
    private double finalCost;

    public BillModel(int id, String month, int unit, int rebate,
                     double totalCharges, double finalCost) {
        this.id           = id;
        this.month        = month;
        this.unit         = unit;
        this.rebate       = rebate;
        this.totalCharges = totalCharges;
        this.finalCost    = finalCost;
    }

    public int getId()              { return id; }
    public String getMonth()        { return month; }
    public int getUnit()            { return unit; }
    public int getRebate()          { return rebate; }
    public double getTotalCharges() { return totalCharges; }
    public double getFinalCost()    { return finalCost; }
}