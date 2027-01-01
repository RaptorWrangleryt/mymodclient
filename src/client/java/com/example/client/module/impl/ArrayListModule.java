package com.example.client.module.impl;

import com.example.client.module.HudModule;

public class ArrayListModule extends HudModule {

    public ArrayListModule() {
        super("Array List", "Shows enabled modules on the screen", -1, 8);
        setEnabled(true);
    }

    @Override
    public String getText() {
        return "";
    }
}
