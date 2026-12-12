package com.umbra.module;

/** A number option shown as a slider. */
public final class Slider {

    public final String id, name;
    public final float min, max, step;
    public float value;

    public Slider(String id, String name, float min, float max, float step, float value) {
        this.id = id;
        this.name = name;
        this.min = min;
        this.max = max;
        this.step = step;
        this.value = value;
    }

    public void set(float v) {
        v = Math.max(min, Math.min(max, v));
        value = Math.round((v - min) / step) * step + min;
    }

    /** 0..1 position of the knob. */
    public float fraction() {
        return (value - min) / (max - min);
    }

    public String text() {
        return step >= 1f ? String.valueOf(Math.round(value)) : String.valueOf(Math.round(value * 10f) / 10f);
    }
}
