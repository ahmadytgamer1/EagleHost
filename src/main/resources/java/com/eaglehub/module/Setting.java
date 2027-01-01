package com.eaglehub.module;

public abstract class Setting<T> {
    private final String name;
    private final String description;
    private T value;

    protected Setting(String name, String description, T defaultValue) {
        this.name = name;
        this.description = description;
        this.value = defaultValue;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public T getValue() {
        return value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public static class Bool extends Setting<Boolean> {
        public Bool(String name, String description, boolean defaultValue) {
            super(name, description, defaultValue);
        }

        public void toggle() {
            setValue(!getValue());
        }
    }

    public static class Slider extends Setting<Float> {
        private final float min;
        private final float max;
        private final String suffix;

        public Slider(String name, String description, float defaultValue, float min, float max, String suffix) {
            super(name, description, defaultValue);
            this.min = min;
            this.max = max;
            this.suffix = suffix;
        }

        public float getMin() {
            return min;
        }

        public float getMax() {
            return max;
        }

        public String getSuffix() {
            return suffix;
        }

        public void setNormalized(float norm) {
            float clamped = Math.max(0f, Math.min(1f, norm));
            setValue(min + clamped * (max - min));
        }

        public float getNormalized() {
            return (getValue() - min) / Math.max(0.0001f, (max - min));
        }
    }
}
