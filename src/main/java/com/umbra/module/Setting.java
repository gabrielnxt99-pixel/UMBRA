package com.umbra.module;

/** An on/off option shown as a checkbox. */
public final class Setting {

    public final String id;
    public final String name;
    public boolean value;

    public Setting(String id, String name, boolean value) {
        this.id = id;
        this.name = name;
        this.value = value;
    }
}
