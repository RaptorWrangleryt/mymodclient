package com.example.client.module.impl;

import com.example.client.module.HudModule;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ClockModule extends HudModule {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    public ClockModule() {
        super("Clock", "Shows your real-world time", 4, 28);
    }

    @Override
    public String getText() {
        return LocalTime.now().format(FORMAT);
    }
}
