package model;

public final class Particle {
    private static final double RADIUS = 8.0;
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    private final ParticleColor color;

    public Particle(double x, double y, double velocityX, double velocityY, ParticleColor color) {
        if (!Double.isFinite(x) || !Double.isFinite(y)
                || !Double.isFinite(velocityX) || !Double.isFinite(velocityY)) {
            throw new IllegalArgumentException("Position and velocity must be finite");
        }
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.color = java.util.Objects.requireNonNull(color);
    }

    public static double radius() { return RADIUS; }
    public double x() { return x; }
    public double y() { return y; }
    public double velocityX() { return velocityX; }
    public double velocityY() { return velocityY; }
    public ParticleColor color() { return color; }

    void move(double seconds) {
        x += velocityX * seconds;
        y += velocityY * seconds;
    }

    void reflectAtBorders(double width, double height) {
        if (x < RADIUS) {
            x = RADIUS;
            velocityX = Math.abs(velocityX);
        } else if (x > width - RADIUS) {
            x = width - RADIUS;
            velocityX = -Math.abs(velocityX);
        }
        if (y < RADIUS) {
            y = RADIUS;
            velocityY = Math.abs(velocityY);
        } else if (y > height - RADIUS) {
            y = height - RADIUS;
            velocityY = -Math.abs(velocityY);
        }
    }

    void collideWith(Particle other) {
        double dx = other.x - x;
        double dy = other.y - y;
        double distanceSquared = dx * dx + dy * dy;
        double diameter = 2 * RADIUS;
        if (distanceSquared > diameter * diameter) {
            return;
        }
        double distance = Math.sqrt(distanceSquared);
        double nx = distance > 0 ? dx / distance : 1;
        double ny = distance > 0 ? dy / distance : 0;
        double relativeNormalVelocity = (velocityX - other.velocityX) * nx
                + (velocityY - other.velocityY) * ny;
        // Equal masses exchange only the normal component, and only while approaching.
        if (relativeNormalVelocity > 0) {
            velocityX -= relativeNormalVelocity * nx;
            velocityY -= relativeNormalVelocity * ny;
            other.velocityX += relativeNormalVelocity * nx;
            other.velocityY += relativeNormalVelocity * ny;
        }
        double correction = (diameter - distance) / 2;
        x -= correction * nx;
        y -= correction * ny;
        other.x += correction * nx;
        other.y += correction * ny;
    }
}
