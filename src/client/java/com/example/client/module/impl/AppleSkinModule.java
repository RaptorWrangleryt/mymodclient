package com.example.client.module.impl;

import com.example.client.module.Module;

public class AppleSkinModule extends Module {

    public AppleSkinModule() {
        super(
                "AppleSkin",
                "Shows predicted hunger and saturation on the hunger bar"
        );

        setEnabled(true);
    }
}