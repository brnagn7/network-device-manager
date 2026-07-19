package com.edmooney.networkdevicemanager.service;

import com.edmooney.networkdevicemanager.model.NetworkDevice;

import java.io.IOException;
import java.net.InetAddress;

public class PingService {

    public boolean ping(NetworkDevice device) {
        try {
            InetAddress address =
                    InetAddress.getByName(device.getIpAddress());

            boolean online = address.isReachable(2000);

            device.setOnline(online);

            return online;

        } catch (IOException e) {
            device.setOnline(false);
            return false;
        }
    }
}