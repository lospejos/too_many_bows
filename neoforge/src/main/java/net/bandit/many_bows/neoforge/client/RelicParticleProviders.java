package net.bandit.many_bows.neoforge.client;

import dev.architectury.registry.registries.RegistrySupplier;
import net.bandit.many_bows.ManyBowsMod;
import net.bandit.many_bows.client.particle.EventideStarParticle;
import net.bandit.many_bows.client.particle.RelicCombatParticle;
import net.bandit.many_bows.registry.RelicParticleRegistry;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class RelicParticleProviders {
    private static final DependentDeferredRegister.ParticleProviders PROVIDERS =
            DependentDeferredRegister.createParticleProviders(ManyBowsMod.MOD_ID);

    private RelicParticleProviders() {}

    /** Client only: call from the mod constructor. */
    public static void register(IEventBus modBus) {
        add(RelicParticleRegistry.FALLING_STAR, EventideStarParticle.Provider::new);
        add(RelicParticleRegistry.RITUAL_STAR, s -> new EventideStarParticle.Provider(s, EventideStarParticle.Mode.RITUAL));
        add(RelicParticleRegistry.ANGEL_TRAIL, s -> new EventideStarParticle.Provider(s, EventideStarParticle.Mode.ANGEL));
        add(RelicParticleRegistry.STAR_BEACON, s -> new EventideStarParticle.Provider(s, EventideStarParticle.Mode.BEACON));
        add(RelicParticleRegistry.GOLD_SPARK, s -> new RelicCombatParticle.Provider(s, RelicCombatParticle.Mode.SPARK));
        add(RelicParticleRegistry.PRECISION_HALO, s -> new RelicCombatParticle.Provider(s, RelicCombatParticle.Mode.HALO));
        add(RelicParticleRegistry.SEVERANCE_FLASH, s -> new RelicCombatParticle.Provider(s, RelicCombatParticle.Mode.FRACTURE));
        add(RelicParticleRegistry.WYRM_MAW, s -> new RelicCombatParticle.Provider(s, RelicCombatParticle.Mode.MAW));
        add(RelicParticleRegistry.WYRM_SHOCKWAVE, s -> new RelicCombatParticle.Provider(s, RelicCombatParticle.Mode.SHOCKWAVE));
        PROVIDERS.register(modBus);
    }

    private static void add(RegistrySupplier<SimpleParticleType> type,
                            ParticleResources.SpriteParticleRegistration<SimpleParticleType> registration) {
        DeferredHolder<ParticleType<?>, SimpleParticleType> holder =
                DeferredHolder.create(Registries.PARTICLE_TYPE, type.getId());
        PROVIDERS.registerSpriteRegistration(holder, registration);
    }
}
