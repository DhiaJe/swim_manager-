package com.swimmanager.util;

import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.scene.paint.Color;


public class IconUtils {

    // Navigation Icons
    public static FontIcon dashboard() {
        return createIcon(FontAwesomeSolid.TACHOMETER_ALT, "#64748b", 18);
    }

    public static FontIcon swimmers() {
        return createIcon(FontAwesomeSolid.SWIMMER, "#64748b", 18);
    }

    public static FontIcon trainers() {
        return createIcon(FontAwesomeSolid.USER_TIE, "#64748b", 18);
    }

    public static FontIcon competitions() {
        return createIcon(FontAwesomeSolid.TROPHY, "#64748b", 18);
    }

    public static FontIcon schedule() {
        return createIcon(FontAwesomeSolid.CALENDAR_ALT, "#64748b", 18);
    }

    public static FontIcon users() {
        return createIcon(FontAwesomeSolid.USERS, "#64748b", 18);
    }

    public static FontIcon logout() {
        return createIcon(FontAwesomeSolid.SIGN_OUT_ALT, "#ef4444", 18);
    }

    public static FontIcon profile() {
        return createIcon(FontAwesomeSolid.USER_CIRCLE, "#64748b", 18);
    }

    // Action Icons
    public static FontIcon add() {
        return createIcon(FontAwesomeSolid.PLUS, "#3b82f6", 14);
    }

    public static FontIcon edit() {
        return createIcon(FontAwesomeSolid.EDIT, "#3b82f6", 14);
    }

    public static FontIcon delete() {
        return createIcon(FontAwesomeSolid.TRASH_ALT, "#ef4444", 14);
    }

    public static FontIcon save() {
        return createIcon(FontAwesomeSolid.SAVE, "#10b981", 14);
    }

    public static FontIcon cancel() {
        return createIcon(FontAwesomeSolid.TIMES, "#64748b", 14);
    }

    public static FontIcon search() {
        return createIcon(FontAwesomeSolid.SEARCH, "#64748b", 14);
    }

    public static FontIcon filter() {
        return createIcon(FontAwesomeSolid.FILTER, "#64748b", 14);
    }

    public static FontIcon refresh() {
        return createIcon(FontAwesomeSolid.SYNC_ALT, "#3b82f6", 14);
    }

    // Stat Card Icons
    public static FontIcon swimmerLarge() {
        return createIcon(FontAwesomeSolid.SWIMMER, "rgba(255,255,255,0.3)", 42);
    }

    public static FontIcon trainerLarge() {
        return createIcon(FontAwesomeSolid.USER_TIE, "rgba(255,255,255,0.3)", 42);
    }

    public static FontIcon trophyLarge() {
        return createIcon(FontAwesomeSolid.TROPHY, "rgba(255,255,255,0.3)", 42);
    }

    public static FontIcon calendarLarge() {
        return createIcon(FontAwesomeSolid.CALENDAR_CHECK, "rgba(255,255,255,0.3)", 42);
    }

    // Info Icons
    public static FontIcon location() {
        return createIcon(FontAwesomeSolid.MAP_MARKER_ALT, "#64748b", 12);
    }

    public static FontIcon clock() {
        return createIcon(FontAwesomeSolid.CLOCK, "#64748b", 12);
    }

    public static FontIcon email() {
        return createIcon(FontAwesomeSolid.ENVELOPE, "#64748b", 12);
    }

    public static FontIcon phone() {
        return createIcon(FontAwesomeSolid.PHONE, "#64748b", 12);
    }

    public static FontIcon tag() {
        return createIcon(FontAwesomeSolid.TAG, "#64748b", 12);
    }

    public static FontIcon usersSmall() {
        return createIcon(FontAwesomeSolid.USERS, "#64748b", 12);
    }

    // Calendar Navigation
    public static FontIcon chevronLeft() {
        return createIcon(FontAwesomeSolid.CHEVRON_LEFT, "#64748b", 14);
    }

    public static FontIcon chevronRight() {
        return createIcon(FontAwesomeSolid.CHEVRON_RIGHT, "#64748b", 14);
    }

    // Status Icons
    public static FontIcon checkCircle() {
        return createIcon(FontAwesomeSolid.CHECK_CIRCLE, "#10b981", 14);
    }

    public static FontIcon warning() {
        return createIcon(FontAwesomeSolid.EXCLAMATION_TRIANGLE, "#f59e0b", 14);
    }

    public static FontIcon error() {
        return createIcon(FontAwesomeSolid.TIMES_CIRCLE, "#ef4444", 14);
    }

    public static FontIcon info() {
        return createIcon(FontAwesomeSolid.INFO_CIRCLE, "#3b82f6", 14);
    }

    /**
     * Create a FontIcon with specified icon, color, and size.
     */
    public static FontIcon createIcon(FontAwesomeSolid icon, String color, int size) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(size);
        if (color.startsWith("rgba")) {
            fontIcon.setIconColor(Color.web(color.replace("rgba", "rgb").split(",")[0] + "," +
                    color.split(",")[1] + "," + color.split(",")[2].replace(")", "") + ")"));
        } else {
            fontIcon.setIconColor(Color.web(color));
        }
        return fontIcon;
    }

    /**
     * Create a white icon for dark backgrounds.
     */
    public static FontIcon whiteIcon(FontAwesomeSolid icon, int size) {
        FontIcon fontIcon = new FontIcon(icon);
        fontIcon.setIconSize(size);
        fontIcon.setIconColor(Color.WHITE);
        return fontIcon;
    }
}
