package model;

public class Vehicle {
    private int vehicleID;
    private int userID;
    private String licensePlate;
    private String vehicleType;

    public Vehicle() {
    }

    public Vehicle(int vehicleID, int userID, String licensePlate, String vehicleType) {
        this.vehicleID = vehicleID;
        this.userID = userID;
        this.licensePlate = licensePlate;
        this.vehicleType = vehicleType;
    }

    public int getVehicleID() {
        return vehicleID;
    }

    public void setVehicleID(int vehicleID) {
        this.vehicleID = vehicleID;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }
}
