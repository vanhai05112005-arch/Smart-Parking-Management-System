package model;

public class ParkingSpot {
    private int spotID;
    private int zoneID;
    private String spotName;
    private String type;
    private String status;

    public ParkingSpot() {
    }

    public ParkingSpot(int spotID, int zoneID, String spotName, String type, String status) {
        this.spotID = spotID;
        this.zoneID = zoneID;
        this.spotName = spotName;
        this.type = type;
        this.status = status;
    }

    public int getSpotID() {
        return spotID;
    }

    public void setSpotID(int spotID) {
        this.spotID = spotID;
    }

    public int getZoneID() {
        return zoneID;
    }

    public void setZoneID(int zoneID) {
        this.zoneID = zoneID;
    }

    public String getSpotName() {
        return spotName;
    }

    public void setSpotName(String spotName) {
        this.spotName = spotName;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "ParkingSpot{" + "spotName=" + spotName + ", status=" + status + '}';
    }
}
