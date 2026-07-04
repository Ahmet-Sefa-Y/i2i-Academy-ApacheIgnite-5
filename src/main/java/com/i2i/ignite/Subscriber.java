package com.i2i.ignite;

public class Subscriber {

    private final String customerId;
    private double dataUsage;
    private int smsUsage;
    private int callUsage;

    public Subscriber(String customerId, double dataUsage, int smsUsage, int callUsage) {
        this.customerId = customerId;
        this.dataUsage = dataUsage;
        this.smsUsage = smsUsage;
        this.callUsage = callUsage;
    }

    public String getCustomerId() {
        return customerId;
    }

    public double getDataUsage() {
        return dataUsage;
    }

    public int getSmsUsage() {
        return smsUsage;
    }

    public int getCallUsage() {
        return callUsage;
    }

    public void addUsage(double dataAmount, int smsAmount, int callAmount) {
        dataUsage += dataAmount;
        smsUsage += smsAmount;
        callUsage += callAmount;
    }

    @Override
    public String toString() {
        return "Subscriber{" +
                "customerId='" + customerId + '\'' +
                ", dataUsage=" + String.format(java.util.Locale.US, "%.2f", dataUsage) + " MB" +
                ", smsUsage=" + smsUsage +
                ", callUsage=" + callUsage + " minutes" +
                '}';
    }
}