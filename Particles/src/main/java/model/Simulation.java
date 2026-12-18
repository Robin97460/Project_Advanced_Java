package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

public final class Simulation {
    private static final int PARTICLE_COUNT = 250;
    private static final double INITIAL_SPEED = 150;
    private final double width;
    private final double height;
    private final List<Particle> particles;

    public Simulation(double width, double height, List<Particle> particles) {
        if (!Double.isFinite(width) || !Double.isFinite(height)
                || width <= 2 * Particle.radius() || height <= 2 * Particle.radius()) {
            throw new IllegalArgumentException("The simulation area is too small");
        }
        this.width = width;
        this.height = height;
        this.particles = List.copyOf(particles);
        if (this.particles.stream().distinct().count() != this.particles.size()) {
            throw new IllegalArgumentException("A particle cannot be included twice");
        }
        if (this.particles.stream().anyMatch(p -> p.x() < Particle.radius()
                || p.x() > width - Particle.radius() || p.y() < Particle.radius()
                || p.y() > height - Particle.radius())) {
            throw new IllegalArgumentException("Particles must start inside the area");
        }
    }

    public static Simulation random(double width, double height, RandomGenerator random) {
        new Simulation(width, height, List.of());
        Objects.requireNonNull(random);
        List<Particle> particles = new ArrayList<>();
        double radius = Particle.radius();
        for (int attempt = 0; particles.size() < PARTICLE_COUNT && attempt < 150_000; attempt++) {
            double x = radius + random.nextDouble() * (width - 2 * radius);
            double y = radius + random.nextDouble() * (height - 2 * radius);
            boolean free = particles.stream().noneMatch(p ->
                    Math.hypot(p.x() - x, p.y() - y) <= 2 * radius);
            if (free) {
                double angle = random.nextDouble(2 * Math.PI);
                int[] channels = {random.nextInt(60, 256), random.nextInt(60, 256),
                        random.nextInt(60, 256)};
                channels[random.nextInt(3)] = 255;
                particles.add(new Particle(x, y, INITIAL_SPEED * Math.cos(angle),
                        INITIAL_SPEED * Math.sin(angle),
                        new ParticleColor(channels[0], channels[1], channels[2])));
            }
        }
        if (particles.size() != PARTICLE_COUNT) {
            throw new IllegalArgumentException("Not enough space for " + PARTICLE_COUNT + " separate particles");
        }
        return new Simulation(width, height, particles);
    }

    public List<Particle> particles() { return particles; }

    public void step(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0 || seconds > 1) {
            throw new IllegalArgumentException("A step must be between zero and one second");
        }
        double remaining = seconds;
        while (remaining > 0) {
            double maxSpeed = particles.stream()
                    .mapToDouble(p -> Math.hypot(p.velocityX(), p.velocityY())).max().orElse(0);
            // Recompute after each collision: individual speeds can increase in elastic shocks.
            double dt = Math.min(remaining, Math.min(1.0 / 240,
                    maxSpeed > 0 ? Particle.radius() / (4 * maxSpeed) : remaining));
            particles.forEach(p -> {
                p.move(dt);
                p.reflectAtBorders(width, height);
            });
            for (int i = 0; i < particles.size(); i++) {
                for (int j = i + 1; j < particles.size(); j++) {
                    particles.get(i).collideWith(particles.get(j));
                }
            }
            particles.forEach(p -> p.reflectAtBorders(width, height));
            remaining -= dt;
        }
    }
}
