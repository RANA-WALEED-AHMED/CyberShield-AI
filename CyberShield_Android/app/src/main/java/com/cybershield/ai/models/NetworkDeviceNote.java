package com.cybershield.ai.models;

/**
 * User-documented trusted network device entry (defensive inventory without unauthorized scanning).
 */
public class NetworkDeviceNote {
    private long id;
    private String deviceName;
    private String deviceType;
    private String trustNote;
    private long addedAt;

    public NetworkDeviceNote() {}

    public NetworkDeviceNote(long id, String deviceName, String deviceType, String trustNote, long addedAt) {
        this.id = id;
        this.deviceName = deviceName;
        this.deviceType = deviceType;
        this.trustNote = trustNote;
        this.addedAt = addedAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getDeviceName() { return deviceName; }
    public void setDeviceName(String deviceName) { this.deviceName = deviceName; }

    public String getDeviceType() { return deviceType; }
    public void setDeviceType(String deviceType) { this.deviceType = deviceType; }

    public String getTrustNote() { return trustNote; }
    public void setTrustNote(String trustNote) { this.trustNote = trustNote; }

    public long getAddedAt() { return addedAt; }
    public void setAddedAt(long addedAt) { this.addedAt = addedAt; }
}
