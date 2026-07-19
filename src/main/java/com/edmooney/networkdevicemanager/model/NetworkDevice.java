package com.edmooney.networkdevicemanager.model;

public class NetworkDevice {

    private int id;
    private String hostname;
    private String ipAddress;
    private boolean online;
    private String lastChecked;

    public String getLastChecked() {
        return lastChecked;
    }

    public void setLastChecked(String lastChecked) {
        this.lastChecked = lastChecked;
    }

    public void setId(int id) {
        this.id = id;
    }

    public NetworkDevice(String hostname, String ipAddress) {
        this.hostname = hostname;
        this.ipAddress = ipAddress;
        this.online = false;
    }

    public NetworkDevice(int id, String hostname, String ipAddress) {
        this.id = id;
        this.hostname = hostname;
        this.ipAddress = ipAddress;
        this.online = false;
    }

    public int getId() {
        return id;
    }

    public String getHostname() {
        return hostname;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public void setHostname(String hostname) {
        this.hostname = hostname;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
}