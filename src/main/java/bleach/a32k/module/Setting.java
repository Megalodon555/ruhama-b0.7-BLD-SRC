package bleach.a32k.module;

import net.minecraft.util.math.MathHelper;

public abstract class Setting {
    public final String name;

    Setting(String name) {
        this.name = name;
    }

    public abstract String save();
    public abstract void load(String value);

    public static final class Toggle extends Setting {
        public boolean enabled;

        public Toggle(String name, boolean enabled) {
            super(name);
            this.enabled = enabled;
        }

        @Override public String save() { return Boolean.toString(enabled); }
        @Override public void load(String value) { enabled = Boolean.parseBoolean(value); }
    }

    public static final class Slider extends Setting {
        public final double min;
        public final double max;
        private final double scale;
        private double value;

        public Slider(String name, double min, double max, double value, int decimals) {
            super(name);
            this.min = min;
            this.max = max;
            this.scale = Math.pow(10, decimals);
            set(value);
        }

        public double get() { return value; }

        public void set(double value) {
            if (Double.isFinite(value)) {
                this.value = MathHelper.clamp(Math.round(value * scale) / scale, min, max);
            }
        }

        @Override public String save() { return Double.toString(value); }

        @Override public void load(String value) {
            try {
                set(Double.parseDouble(value));
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public static final class Mode extends Setting {
        private final String[] choices;
        private int index;

        public Mode(String name, String... choices) {
            super(name);
            this.choices = choices.clone();
        }

        public void next() { index = (index + 1) % choices.length; }
        @Override public String save() { return choices[index]; }

        void loadLegacyIndex(String value) {
            try {
                int number = Integer.parseInt(value);
                if (number >= 0 && number < choices.length) index = number;
            } catch (NumberFormatException ignored) {
            }
        }

        @Override public void load(String value) {
            for (int i = 0; i < choices.length; i++) {
                if (choices[i].equals(value)) {
                    index = i;
                    return;
                }
            }
        }
    }
}
