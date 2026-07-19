package com.edmooney.networkdevicemanager.service;

import com.edmooney.networkdevicemanager.model.NetworkDevice;

import java.io.IOException;

public class PingService {

    public boolean ping(NetworkDevice device) {

        try {
            Process process = new ProcessBuilder(
                    "ping",
                    "-c",
                    "1",
                    "-W",
                    "2000",
                    device.getIpAddress()
            ).start();

            int exitCode = process.waitFor();

            boolean online = exitCode == 0;

            device.setOnline(online);

            return online;

        } catch (IOException | InterruptedException e) {
            device.setOnline(false);
            return false;
        }
    }
}