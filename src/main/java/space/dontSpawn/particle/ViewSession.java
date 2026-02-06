package space.dontSpawn.particle;

import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ViewSession {

    private final UUID playerUUID;
    private Particle particleType;
    private double density;

    public ViewSession(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.particleType = Particle.FLAME;
        this.density = 0.5;
    }

    public UUID getPlayerUUID() {
        return playerUUID;
    }

    public Particle getParticleType() {
        return particleType;
    }

    public void setParticleType(Particle particleType) {
        this.particleType = particleType;
    }

    public double getDensity() {
        return density;
    }

    public void setDensity(double density) {
        this.density = density;
    }
}