package model;

public class Pricing {

    private int id;
    private String vehicleType;
    private double price;

    public Pricing() {
    }

    public Pricing(int id, String vehicleType, double price) {
        this.id = id;
        this.vehicleType = vehicleType;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
