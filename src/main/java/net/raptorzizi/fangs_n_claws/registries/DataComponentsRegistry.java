package net.raptorzizi.fangs_n_claws.registries;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import net.raptorzizi.fangs_n_claws.item.BackstabCooldown;

public class DataComponentsRegistry {

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FangsClawsMod.MOD_ID);

    // Dagger
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BackstabCooldown>> BACKSTAB_COOLDOWN =
            COMPONENTS.registerComponentType("backstab_cooldown", builder -> builder
                    .persistent(BackstabCooldown.CODEC)
                    .networkSynchronized(BackstabCooldown.STREAM_CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BackstabCooldown>> SHADOW_STEP_COOLDOWN =
            COMPONENTS.registerComponentType("shadow_step_cooldown", builder -> builder
                    .persistent(BackstabCooldown.CODEC)
                    .networkSynchronized(BackstabCooldown.STREAM_CODEC));

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
