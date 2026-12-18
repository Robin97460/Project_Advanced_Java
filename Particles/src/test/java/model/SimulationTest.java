package model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class SimulationTest {
    private static final ParticleColor COLOR = new ParticleColor(255, 100, 60);

    @Test
    void initialParticlesAreSeparateAndHaveTheRequestedSpeed() {
        List<Particle> particles = Simulation.random(1280, 720, new Random(42)).particles();
        assertEquals(250, particles.size());
        for (int i = 0; i < particles.size(); i++) {
            Particle p = particles.get(i);
            assertEquals(8, Particle.radius());
            assertEquals(150, Math.hypot(p.velocityX(), p.velocityY()), 1e-10);
            for (int j = i + 1; j < particles.size(); j++) {
                Particle other = particles.get(j);
                assertTrue(Math.hypot(p.x() - other.x(), p.y() - other.y()) > 16);
            }
        }
        assertThrows(UnsupportedOperationException.class, () -> particles.clear());
    }

    @Test
    void headOnCollisionExchangesVelocities() {
        Particle first = new Particle(100, 100, 100, 0, COLOR);
        Particle second = new Particle(117, 100, -40, 0, COLOR);
        Simulation simulation = new Simulation(400, 200, List.of(first, second));
        simulation.step(0.02);
        assertEquals(-40, first.velocityX(), 1e-10);
        assertEquals(100, second.velocityX(), 1e-10);
        assertEquals(0, first.velocityY(), 1e-10);
        assertEquals(0, second.velocityY(), 1e-10);
    }

    @Test
    void obliqueCollisionPreservesEnergyAndMomentum() {
        Particle first = new Particle(100, 100, 100, 30, COLOR);
        Particle second = new Particle(112, 108, -40, -20, COLOR);
        double energy = energy(List.of(first, second));
        first.collideWith(second);
        assertEquals(60, first.velocityX() + second.velocityX(), 1e-10);
        assertEquals(10, first.velocityY() + second.velocityY(), 1e-10);
        assertEquals(energy, energy(List.of(first, second)), 1e-8);
        assertNotEquals(100, first.velocityX());
    }

    @Test
    void separatingParticlesDoNotBounceAgain() {
        Particle first = new Particle(100, 100, -40, 0, COLOR);
        Particle second = new Particle(115, 100, 100, 0, COLOR);
        first.collideWith(second);
        assertEquals(-40, first.velocityX());
        assertEquals(100, second.velocityX());
        assertEquals(16, second.x() - first.x(), 1e-10);
    }

    @Test
    void coincidentCentersRemainFinite() {
        Particle first = new Particle(100, 100, 100, 0, COLOR);
        Particle second = new Particle(100, 100, -40, 0, COLOR);
        first.collideWith(second);
        assertTrue(Double.isFinite(first.x()));
        assertEquals(16, Math.hypot(first.x() - second.x(), first.y() - second.y()), 1e-10);
        assertEquals(11600, energy(List.of(first, second)), 1e-8);
    }

    @Test
    void particlesStayInsideAndConserveEnergyForOneThousandSteps() {
        for (int seed = 0; seed < 3; seed++) {
            Simulation simulation = Simulation.random(1280, 720, new Random(seed));
            double initialEnergy = energy(simulation.particles());
            for (int step = 0; step < 1000; step++) {
                simulation.step(1.0 / 60);
                assertEquals(250, simulation.particles().size());
                for (Particle p : simulation.particles()) {
                    assertTrue(p.x() >= 8 && p.x() <= 1272);
                    assertTrue(p.y() >= 8 && p.y() <= 712);
                }
                assertEquals(initialEnergy, energy(simulation.particles()), initialEnergy * 1e-10);
            }
        }
    }

    @Test
    void allFourBordersReflectVelocity() {
        Particle topLeft = new Particle(8, 8, -150, -100, COLOR);
        Particle bottomRight = new Particle(192, 192, 150, 100, COLOR);
        Simulation simulation = new Simulation(200, 200, List.of(topLeft, bottomRight));
        simulation.step(1.0 / 60);
        assertEquals(150, topLeft.velocityX());
        assertEquals(100, topLeft.velocityY());
        assertEquals(-150, bottomRight.velocityX());
        assertEquals(-100, bottomRight.velocityY());
    }

    @Test
    void fastParticlesDoNotPassThroughEachOther() {
        Particle first = new Particle(100, 100, 10000, 0, COLOR);
        Particle second = new Particle(200, 100, -10000, 0, COLOR);
        Simulation simulation = new Simulation(1000, 200, List.of(first, second));
        simulation.step(0.006);
        assertEquals(-10000, first.velocityX());
        assertEquals(10000, second.velocityX());
        assertTrue(first.x() < second.x());
    }

    @Test
    void invalidInputIsRejectedAndZeroTimeDoesNotMoveParticles() {
        Particle p = new Particle(100, 100, 100, 0, COLOR);
        Simulation simulation = new Simulation(200, 200, List.of(p));
        simulation.step(0);
        assertEquals(100, p.x());
        assertThrows(IllegalArgumentException.class, () -> simulation.step(-1));
        assertThrows(IllegalArgumentException.class, () -> simulation.step(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> simulation.step(2));
        assertThrows(IllegalArgumentException.class, () -> new Simulation(10, 10, List.of()));
        assertThrows(IllegalArgumentException.class, () -> new Simulation(200, 200, List.of(p, p)));
        assertThrows(IllegalArgumentException.class, () -> new Particle(0, 0, Double.NaN, 0, COLOR));
        assertThrows(IllegalArgumentException.class, () -> new ParticleColor(256, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> Simulation.random(20, 20, new Random(1)));
    }

    private double energy(List<Particle> particles) {
        return particles.stream().mapToDouble(p ->
                p.velocityX() * p.velocityX() + p.velocityY() * p.velocityY()).sum();
    }
}
