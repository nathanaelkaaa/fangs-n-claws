package net.raptorzizi.fangs_n_claws.biome;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.raptorzizi.fangs_n_claws.FangsClawsMod;
import org.jetbrains.annotations.Nullable;

public final class FncBiomes {

    public static final ResourceKey<Biome> END_VERMICITE_CAVE =
            ResourceKey.create(Registries.BIOME, FangsClawsMod.id("end_vermicite_cave"));

    private FncBiomes() { }

    @Nullable
    public static Holder<Biome> endVermiciteCave() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        return server.registryAccess().registry(Registries.BIOME)
                .flatMap(registry -> registry.getHolder(END_VERMICITE_CAVE))
                .orElse(null);
    }
}
