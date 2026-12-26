package com.freerdp.freerdpcore.services;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class KeyInterceptor extends AccessibilityService {
    private static volatile boolean sessionActive = false;
    private static KeyEventListener activeListener = null;

    public interface KeyEventListener {
        boolean onInterceptedKeyEvent(KeyEvent event);
    }

    public static void setSessionActive(boolean active, KeyEventListener listener) {
        sessionActive = active;
        activeListener = active ? listener : null;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.flags = AccessibilityServiceInfo.FLAG_REQUEST_FILTER_KEY_EVENTS;
        info.eventTypes = 0; // Don't listen to UI bloat events
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        setServiceInfo(info);
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        if (sessionActive && activeListener != null) {
            return activeListener.onInterceptedKeyEvent(event);
        }
        return super.onKeyEvent(event);
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {}
    @Override public void onInterrupt() {}
}
