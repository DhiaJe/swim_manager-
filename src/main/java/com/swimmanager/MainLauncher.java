package com.swimmanager;

/**
 * A standard Java class used as the entry point to bypass JavaFX module system
 * issues
 * when running from a shaded Fat JAR.
 */
public class MainLauncher {
    public static void main(String[] args) {
        SwimManagementApp.main(args);
    }
}
