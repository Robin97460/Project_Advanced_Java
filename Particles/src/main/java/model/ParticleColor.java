package model;

/** RGB color independent of any graphics library. */
public record ParticleColor(int red, int green, int blue) {
    public ParticleColor {
        if (red < 0 || red > 255 || green < 0 || green > 255 || blue < 0 || blue > 255) {
            throw new IllegalArgumentException("Color channels must be between 0 and 255");
        }
    }
}
