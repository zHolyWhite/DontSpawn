package space.dontSpawn.particle;

import org.bukkit.Particle;

import java.util.UUID;

public class ViewSession {

    private final UUID playerUUID;
    private Particle particleType;
    private double density;

    public ViewSession(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.particleType = Particle.END_ROD; // ✅ IMPROVED: Better default (white, visible, no physics)
        this.density = 1.0; // ✅ IMPROVED: Better default density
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
