package net.raptorzizi.fangs_n_claws.registries;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;

import java.util.ArrayList;
import java.util.List;
import net.raptorzizi.fangs_n_claws.item.AbilityCooldown;
import net.raptorzizi.fangs_n_claws.item.chimera_shield.ChimeraShieldState;

public class DataComponentsRegistry {

    private static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, FangsClawsMod.MOD_ID);

    public static final List<DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>>> ABILITY_COOLDOWNS =
            new ArrayList<>();

    // Dagger
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> BACKSTAB_COOLDOWN =
            abilityCooldown("backstab_cooldown");
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> SHADOW_STEP_COOLDOWN =
            abilityCooldown("shadow_step_cooldown");

    // Chimera shield
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> CHIMERA_SHIELD_COOLDOWN =
            abilityCooldown("chimera_shield_cooldown");

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ChimeraShieldState>> CHIMERA_SHIELD_STATE =
            COMPONENTS.registerComponentType("chimera_shield_state", builder -> builder
                    .persistent(ChimeraShieldState.CODEC)
                    .networkSynchronized(ChimeraShieldState.STREAM_CODEC));

    private static DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> abilityCooldown(String name) {
        DeferredHolder<DataComponentType<?>, DataComponentType<AbilityCooldown>> type =
                COMPONENTS.registerComponentType(name, builder -> builder
                        .persistent(AbilityCooldown.CODEC)
                        .networkSynchronized(AbilityCooldown.STREAM_CODEC));
        ABILITY_COOLDOWNS.add(type);
        return type;
    }

    public static void register(IEventBus eventBus) {
        COMPONENTS.register(eventBus);
    }
}
