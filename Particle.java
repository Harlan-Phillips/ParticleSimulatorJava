import edu.princeton.cs.algs4.StdRandom;

import java.awt.*;
import java.util.Map;

public class Particle {
    public ParticleFlavor flavor;
    public int lifespan;

    public static final int PLANT_LIFESPAN = 150;
    public static final int FLOWER_LIFESPAN = 75;
    public static final int FIRE_LIFESPAN = 10;
    public static final Map<ParticleFlavor, Integer> LIFESPANS =
            Map.of(ParticleFlavor.FLOWER, FLOWER_LIFESPAN,
                   ParticleFlavor.PLANT, PLANT_LIFESPAN,
                   ParticleFlavor.FIRE, FIRE_LIFESPAN);
    public static final Map<ParticleFlavor, Color> COLORS =
            Map.of(
                    ParticleFlavor.EMPTY, Color.black,
                    ParticleFlavor.SAND, Color.YELLOW,
                    ParticleFlavor.BARRIER, Color.GRAY,
                    ParticleFlavor.WATER, Color.BLUE,
                    ParticleFlavor.PLANT, new Color(0, 255, 0),
                    ParticleFlavor.FIRE, new Color(255, 0,0),
                    ParticleFlavor.FOUNTAIN, Color.CYAN,
                    ParticleFlavor.FLOWER, new Color(255, 141, 161)
            );

    public Particle(ParticleFlavor flavor) {
        this.flavor = flavor;
        lifespan = LIFESPANS.getOrDefault(flavor, -1);
    }

    public Color color() {
        if (flavor == ParticleFlavor.FLOWER) {
            double ratio = (double) Math.max(0, Math.min(lifespan, FLOWER_LIFESPAN)) / FLOWER_LIFESPAN;
            int r = 120 + (int) Math.round((255 - 120) * ratio);
            int g = 70 + (int) Math.round((141 - 70) * ratio);
            int b = 80 + (int) Math.round((161 - 80) * ratio);
            return new Color(r, g, b);
        }
        if (flavor == ParticleFlavor.PLANT) {
            double ratio = (double) Math.max(0, Math.min(lifespan, PLANT_LIFESPAN)) / PLANT_LIFESPAN;
            int g = 120 + (int) Math.round((255 - 120) * ratio);
            return new Color(0, g, 0);
        }
        if (flavor == ParticleFlavor.FIRE) {
            double ratio = (double) Math.max(0, Math.min(lifespan, FIRE_LIFESPAN)) / FIRE_LIFESPAN;
            int r = (int) Math.round(255 * ratio);
            return new Color(r, 0, 0);
        }
        return COLORS.get(flavor);
    }

    public void moveInto(Particle other) {
        other.flavor = flavor;
        other.lifespan = lifespan;
        flavor = ParticleFlavor.EMPTY;
        lifespan = -1;
    }

    public void decrementLifespan() {
        if (lifespan > 0) {
            lifespan--;
        }
        if (lifespan == 0) {
            flavor = ParticleFlavor.EMPTY;
            lifespan = -1;
        }
    }

    public void fall(Map<Direction, Particle> neighbors) {
        // then the current particle should moveInto that particle. You’ll want to use your moveInto function from earlier.
        Particle n = neighbors.get(Direction.DOWN);
        if (n.flavor == ParticleFlavor.EMPTY) {
            moveInto(n);
        }
    }

    public void flow(Map<Direction, Particle> neighbors) {
        Integer i = StdRandom.uniformInt(3);
        if (i == 0) {
            Particle ln = neighbors.get(Direction.LEFT);
            if (ln.flavor == ParticleFlavor.EMPTY) {
                moveInto(ln);
            }
        }
        else if (i == 1) {
            Particle rn = neighbors.get(Direction.RIGHT);
            if (rn.flavor == ParticleFlavor.EMPTY) {
                moveInto(rn);
            }
        }
    }

    public void grow(Map<Direction, Particle> neighbors) {
        Integer num = StdRandom.uniform(10);
        Particle neighbor;

        Direction dir = switch (num) {
            case 0 -> Direction.UP;
            case 1 ->  Direction.LEFT;
            case 2 -> Direction.RIGHT;
            default -> null;
        };

        if (dir != null) {
            neighbor = neighbors.get(dir);
            if (neighbor.flavor == ParticleFlavor.EMPTY) {
                neighbor.flavor = flavor;
                neighbor.lifespan = LIFESPANS.get(flavor);
            }
        }
    }

    public void burn(Map<Direction, Particle> neighbors) {
        for (Direction dir : neighbors.keySet()) {
            Particle neighbor = neighbors.get(dir);
            if (neighbor.flavor == ParticleFlavor.PLANT || neighbor.flavor == ParticleFlavor.FLOWER) {
                if (StdRandom.uniformInt(5) < 2) {
                    neighbor.flavor = ParticleFlavor.FIRE;
                    neighbor.lifespan = LIFESPANS.get(ParticleFlavor.FIRE);
                }
            }
        }
    }

    public void action(Map<Direction, Particle> neighbors) {
        if (flavor == ParticleFlavor.EMPTY) {
            return;
        }
        if (flavor != ParticleFlavor.BARRIER) {
            fall(neighbors);
        }
        if (flavor == ParticleFlavor.WATER) {
            flow(neighbors);
        }
        if (flavor == ParticleFlavor.PLANT ||  flavor == ParticleFlavor.FLOWER ) {
            grow(neighbors);
        }
        if (flavor == ParticleFlavor.FIRE) {
            burn(neighbors);
        }
    }
}