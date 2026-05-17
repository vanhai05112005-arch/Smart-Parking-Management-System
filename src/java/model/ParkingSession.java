package model;

import java.util.Date;

public class ParkingSession {
    private int sessionID;
    private int spotID;
    private String licensePlate;
    private Date timeIn;
    private Date timeOut;
    private double fee;
    private String status;
    
    // Thuộc tính phụ khi join lấy thông tin
    private String spotName;

    public ParkingSession() {
    }

    public ParkingSession(int sessionID, int spotID, String licensePlate, Date timeIn, Date timeOut, double fee, String status) {
        this.sessionID = sessionID;
        this.spotID = spotID;
        this.licensePlate = licensePlate;
        this.timeIn = timeIn;
        this.timeOut = timeOut;
        this.fee = fee;
        this.status = status;
    }

    public int getSessionID() {
        return sessionID;
    }

    public void setSessionID(int sessionID) {
        this.sessionID = sessionID;
    }

    public int getSpotID() {
        return spotID;
    }

    public void setSpotID(int spotID) {
        this.spotID = spotID;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public void setLicensePlate(String licensePlate) {
        this.licensePlate = licensePlate;
    }

    public Date getTimeIn() {
        return timeIn;
    }

    public void setTimeIn(Date timeIn) {
        this.timeIn = timeIn;
    }

    public Date getTimeOut() {
        return timeOut;
    }

    public void setTimeOut(Date timeOut) {
        this.timeOut = timeOut;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }
}
