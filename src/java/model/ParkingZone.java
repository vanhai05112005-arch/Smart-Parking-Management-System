package model;

import java.util.List;

public class ParkingZone {
    private int zoneID;
    private String zoneName;
    private String description;
    private int capacity;
    private List<ParkingSpot> spots;

    public ParkingZone() {
    }

    public ParkingZone(int zoneID, String zoneName, String description, int capacity) {
        this.zoneID = zoneID;
        this.zoneName = zoneName;
        this.description = description;
        this.capacity = capacity;
    }

    public int getZoneID() {
        return zoneID;
    }

    public void setZoneID(int zoneID) {
        this.zoneID = zoneID;
    }

    public String getZoneName() {
        return zoneName;
    }

    public void setZoneName(String zoneName) {
        this.zoneName = zoneName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public List<ParkingSpot> getSpots() {
        return spots;
    }

    public void setSpots(List<ParkingSpot> spots) {
        this.spots = spots;
    }

    @Override
    public String toString() {
        return "ParkingZone{" +
                "zoneID=" + zoneID +
                ", zoneName='" + zoneName + '\'' +
                ", description='" + description + '\'' +
                ", capacity=" + capacity +
                '}';
    }
}