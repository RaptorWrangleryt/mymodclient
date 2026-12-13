
package com.example.client.module.impl;

import com.example.client.module.HudModule;

import java.util.ArrayDeque;
import java.util.Deque;

public class KeysModule extends HudModule {

    private final Deque<Long> leftClicks = new ArrayDeque<>();
    private final Deque<Long> rightClicks = new ArrayDeque<>();

    public KeysModule() {
        super("Keys + CPS", "Shows movement keys and clicks per second", 4, 76);
        setEnabled(false);
    }

    public void registerLeftClick() {
        leftClicks.addLast(System.currentTimeMillis());
    }

    public void registerRightClick() {
        rightClicks.addLast(System.currentTimeMillis());
    }

    @Override
    public void onTick() {
        long cutoff = System.currentTimeMillis() - 1000L;

        while (!leftClicks.isEmpty() && leftClicks.peekFirst() < cutoff) {
            leftClicks.removeFirst();
        }

        while (!rightClicks.isEmpty() && rightClicks.peekFirst() < cutoff) {
            rightClicks.removeFirst();
        }
    }

    @Override
    public String getText() {
        var options = MC.options;

        String keys =
                (options.keyUp.isDown() ? "[W]" : " W ")
                + (options.keyLeft.isDown() ? "[A]" : " A ")
                + (options.keyDown.isDown() ? "[S]" : " S ")
                + (options.keyRight.isDown() ? "[D]" : " D ");

        return keys + "\nLMB: " + leftClicks.size()
                + " | RMB: " + rightClicks.size();
    }
}
