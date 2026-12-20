package net.raptorzizi.fangs_n_claws;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.Items;
import net.raptorzizi.fangs_n_claws.entity.chimera_shield.ChimeraShieldSnakeRenderer;
import net.raptorzizi.fangs_n_claws.item.chimera_shield.ChimeraShieldClient;
import net.raptorzizi.fangs_n_claws.entity.grappling_claw.GrapplingClawEntity;
import net.raptorzizi.fangs_n_claws.item.BloodCovenantItem;
import com.mojang.blaze3d.platform.InputConstants;
import net.raptorzizi.fangs_n_claws.util.AcidImmunity;
import net.minecraft.world.entity.Entity;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import com.mojang.blaze3d.shaders.FogShape;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.raptorzizi.fangs_n_claws.network.OwlFlightPayload;
import net.raptorzizi.fangs_n_claws.block.GhostBlock;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.FirePitchforkItemRenderer;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.FirePitchforkRenderer;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.HellFirePitchforkItemRenderer;
import net.raptorzizi.fangs_n_claws.entity.fire_pitchfork.HellFirePitchforkRenderer;
import net.raptorzizi.fangs_n_claws.entity.imp.ImpRenderer;
import net.raptorzizi.fangs_n_claws.entity.minotaur.MinotaurRenderer;
import net.raptorzizi.fangs_n_claws.entity.rat.RatRenderer;
import net.raptorzizi.fangs_n_claws.entity.watcher.WatcherRenderer;
import net.raptorzizi.fangs_n_claws.entity.end_beetle.EndBeetleRenderer;
import net.raptorzizi.fangs_n_claws.entity.chimera.ChimeraRenderer;
import net.raptorzizi.fangs_n_claws.entity.projectile.ChimeraFireballRenderer;
import net.raptorzizi.fangs_n_claws.entity.hell_ogre.HellOgreRenderer;
import net.raptorzizi.fangs_n_claws.entity.ogre.OgreRenderer;
import net.raptorzizi.fangs_n_claws.client.OwlFlightState;
import net.raptorzizi.fangs_n_claws.item.BlowgunItem;
import net.raptorzizi.fangs_n_claws.item.armor.OwlArmorItem;
import net.raptorzizi.fangs_n_claws.item.armor.ShrikeArmorItem;
import net.raptorzizi.fangs_n_claws.registries.EntityRegistry;
import net.raptorzizi.fangs_n_claws.registries.FluidRegistry;
import net.raptorzizi.fangs_n_claws.registries.ItemsRegistry;
import net.raptorzizi.fangs_n_claws.item.amulet.AmuletItem;
import net.raptorzizi.fangs_n_claws.registries.MobEffectsRegistry;

import java.util.function.Supplier;
import net.raptorzizi.fangs_n_claws.entity.projectile.AcidSplitModel;
import net.raptorzizi.fangs_n_claws.entity.projectile.AcidSplitRenderer;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleWormArmRenderer;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleSeraphRenderer;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleGrubRenderer;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleHeraldRenderer;
import net.raptorzizi.fangs_n_claws.entity.purple_worm.PurpleWormRenderer;
import net.raptorzizi.fangs_n_claws.entity.tomahawk.TomahawkRenderer;


@Mod(value = FangsClawsMod.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = FangsClawsMod.MOD_ID, value = Dist.CLIENT)
public class FangsClawsModClient {

    // Acid
    private static final ResourceLocation ACID_STILL = FangsClawsMod.id("block/acid_still");
    private static final ResourceLocation ACID_FLOWING = FangsClawsMod.id("block/acid_flow");

    private static final float ACID_FOG_RED = 0.09F;
    private static final float ACID_FOG_GREEN = 0.42F;
    private static final float ACID_FOG_BLUE = 0.12F;
    private static final float ACID_FOG_START = 0.25F;
    private static final float ACID_FOG_END = 1.0F;
    private static final float ACID_FOG_IMMUNE_START = 0.0F;
    private static final float ACID_FOG_IMMUNE_END = 5.0F;
    private static final float ACID_FOG_SPECTATOR_START = -8.0F;
    private static final float ACID_FOG_SPECTATOR_SCALE = 0.5F;
    public FangsClawsModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        NeoForge.EVENT_BUS.addListener(FangsClawsModClient::onRenderGui);
        NeoForge.EVENT_BUS.addListener(FangsClawsModClient::onMovementInput);
        NeoForge.EVENT_BUS.addListener(FangsClawsModClient::onMouseButton);
        NeoForge.EVENT_BUS.addListener(FangsClawsModClient::onClientTick);
    }

    private static final ResourceLocation BLUR_SHADER =
            ResourceLocation.withDefaultNamespace("shaders/post/blur.json");

    private static boolean blurActive = false;

    static void onRenderGui(RenderGuiEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        BlockPos eyePos      = BlockPos.containing(mc.player.getEyePosition());
        boolean inGhostBlock = mc.level.getBlockState(eyePos).getBlock() instanceof GhostBlock;
        boolean hasVenom     = mc.player.hasEffect(MobEffectsRegistry.VENOM);
        boolean wantsBlur    = inGhostBlock || hasVenom;

        if (wantsBlur && !blurActive) {
            mc.gameRenderer.loadEffect(BLUR_SHADER);
            blurActive = true;
        } else if (!wantsBlur && blurActive) {
            mc.gameRenderer.shutdownEffect();
            blurActive = false;
        }

        int width  = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        if (inGhostBlock) {
            event.getGuiGraphics().fill(0, 0, width, height, 0x8CFFFFFF);
        }
        if (hasVenom) {
            float pulse  = (float)(0.45 + 0.15 * Math.sin(System.currentTimeMillis() / 300.0));
            int   alpha  = (int)(pulse * 255) & 0xFF;
            int   color  = (alpha << 24) | 0x7A00C8; // violet
            event.getGuiGraphics().fill(0, 0, width, height, color);
        }
    }

    static void onMouseButton(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.screen != null) return;
        if (!mc.player.hasEffect(MobEffectsRegistry.VENOM)) return;

        int button = event.getButton();
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT && button != GLFW.GLFW_MOUSE_BUTTON_RIGHT) return;

        event.setCanceled(true);

        int swapped = (button == GLFW.GLFW_MOUSE_BUTTON_LEFT)
                    ? GLFW.GLFW_MOUSE_BUTTON_RIGHT
                    : GLFW.GLFW_MOUSE_BUTTON_LEFT;

        InputConstants.Key swappedKey = InputConstants.Type.MOUSE.getOrCreate(swapped);
        boolean held = event.getAction() != GLFW.GLFW_RELEASE;

        if (held) KeyMapping.click(swappedKey);
        KeyMapping.set(swappedKey, held);
    }

    static void onMovementInput(MovementInputUpdateEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        if (!mc.player.hasEffect(MobEffectsRegistry.VENOM)) return;

        Input input = event.getInput();

        input.forwardImpulse = -input.forwardImpulse;
        boolean tmpUp = input.up;
        input.up   = input.down;
        input.down = tmpUp;

        input.leftImpulse = -input.leftImpulse;
        boolean tmpLeft = input.left;
        input.left  = input.right;
        input.right = tmpLeft;
    }

    private static final double OWL_FLAP_IMPULSE = 0.75;
    private static final double OWL_FLAP_IMPULSE_PER_MISSING = 0.1;
    private static final double OWL_GLIDE_FALL   = -0.2;
    private static final double OWL_GLIDE_FALL_PER_MISSING   = 0.75;
    private static final double SHRIKE_FLAP_BONUS_PER_PIECE  = 0.035;
    private static final double SHRIKE_GLIDE_BONUS_PER_PIECE = 0.02;
    private static boolean owlPrevJumpDown  = false;
    private static boolean owlPrevOnGround  = true;
    private static boolean owlFlapUsed      = false;
    private static boolean owlSentGlideLast = false;
    private static boolean shrikeFlapUsed   = false;

    static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        OwlFlightState.tickLocal();

        Player player = mc.player;
        if (player == null || mc.level == null || mc.isPaused()) {
            owlPrevJumpDown = false;
            owlPrevOnGround = true;
            OwlFlightState.setLocalGliding(false);
            return;
        }

        int owlPieces    = OwlArmorItem.countOwlPieces(player);
        int shrikePieces = ShrikeArmorItem.countShrikePieces(player);
        int flightPieces = owlPieces + shrikePieces;
        boolean canFly = (OwlArmorItem.hasOwlChestplate(player) || ShrikeArmorItem.hasShrikeChestplate(player))
                && !player.getAbilities().flying
                && !player.isFallFlying()
                && !player.isInWater() && !player.isInLava()
                && !player.onClimbable() && !player.isPassenger();

        double flapImpulse = OWL_FLAP_IMPULSE - (4 - flightPieces) * OWL_FLAP_IMPULSE_PER_MISSING
                + shrikePieces * SHRIKE_FLAP_BONUS_PER_PIECE;
        double glideFall   = OWL_GLIDE_FALL   - (4 - flightPieces) * OWL_GLIDE_FALL_PER_MISSING
                + shrikePieces * SHRIKE_GLIDE_BONUS_PER_PIECE;

        boolean jumpDown = mc.options.keyJump.isDown();
        boolean airborne = !player.onGround();
        boolean gliding  = false;
        boolean flapped  = false;

        if (!airborne) {
            owlFlapUsed = false;
            shrikeFlapUsed = false;
        }

        if (canFly && airborne) {
            boolean freshPress = jumpDown && !owlPrevJumpDown && !owlPrevOnGround && !owlFlapUsed;
            if (freshPress) {
                owlFlapUsed = true;
                Vec3 m = player.getDeltaMovement();
                player.setDeltaMovement(m.x, Math.max(m.y, flapImpulse), m.z);
                player.hasImpulse = true;
                player.resetFallDistance();
                OwlFlightState.triggerLocalFlap();
                flapped = true;
            } else if (jumpDown && player.getDeltaMovement().y < 0.0) {
                Vec3 m = player.getDeltaMovement();
                if (m.y < glideFall) player.setDeltaMovement(m.x, glideFall, m.z);
                player.resetFallDistance();
                gliding = true;
            }
        }

        if (gliding || flapped || owlSentGlideLast) {
            PacketDistributor.sendToServer(new OwlFlightPayload(gliding, flapped));
        }
        owlSentGlideLast = gliding;

        if (ShrikeArmorItem.hasShrikeChestplate(player) && player.isFallFlying()) {
            boolean freshPress = jumpDown && !owlPrevJumpDown && !shrikeFlapUsed;
            if (freshPress) {
                shrikeFlapUsed = true;
                Vec3 look = player.getLookAngle();
                double hx = look.x, hz = look.z;
                double hlen = Math.sqrt(hx * hx + hz * hz);
                if (hlen > 1.0e-4) { hx /= hlen; hz /= hlen; }
                Vec3 m = player.getDeltaMovement();
                double up  = flapImpulse * 0.6;
                double fwd = flapImpulse * 0.7;
                player.setDeltaMovement(m.x + hx * fwd, m.y + up, m.z + hz * fwd);
                player.hasImpulse = true;
                OwlFlightState.triggerLocalFlap();
                PacketDistributor.sendToServer(new OwlFlightPayload(false, true));
            }
        }

        OwlFlightState.setLocalGliding(gliding);
        owlPrevJumpDown = jumpDown;
        owlPrevOnGround = player.onGround();
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Amulet
            for (Supplier<AmuletItem> amulet : ItemsRegistry.AMULETS) {
                ItemProperties.register(amulet.get(), FangsClawsMod.id("familiar"),
                        (stack, level, entity, seed) -> AmuletItem.modelState(stack));
            }

            ItemProperties.register(Items.CROSSBOW,
                FangsClawsMod.id("ammo"),
                (stack, level, entity, seed) -> {
                    ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);
                    if (charged == null) return 0f;
                    if (charged.contains(ItemsRegistry.BLACK_HORN.get())) return 1f;
                    if (charged.contains(ItemsRegistry.LONG_FANG.get())) return 0.5f;
                    return 0f;
                });

            ChimeraShieldClient.registerProperties();

            ItemProperties.register(ItemsRegistry.GRAPPLING_CLAW.get(),
                FangsClawsMod.id("cast"),
                (stack, level, entity, seed) -> {
                    if (!(entity instanceof Player player) || !GrapplingClawEntity.isCast(player)) return 0f;
                    boolean mainHand = player.getMainHandItem() == stack;
                    boolean offHand = player.getOffhandItem() == stack
                            && !player.getMainHandItem().is(ItemsRegistry.GRAPPLING_CLAW.get());
                    return mainHand || offHand ? 1f : 0f;
                });

            ItemProperties.register(ItemsRegistry.BLOWGUN.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pulling"),
                (stack, level, entity, seed) ->
                    entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0f : 0.0f);

            ItemProperties.register(ItemsRegistry.BLOWGUN.get(),
                ResourceLocation.fromNamespaceAndPath("minecraft", "pull"),
                (stack, level, entity, seed) -> {
                    if (entity == null || entity.getUseItem() != stack) return 0.0f;
                    int chargeDuration = level != null
                            ? BlowgunItem.getChargeDuration(stack, level)
                            : BlowgunItem.CHARGE_TICKS;
                    int charged = stack.getUseDuration(entity) - entity.getUseItemRemainingTicks();
                    return Math.min(charged / (float) chargeDuration, 1.0f);
                });
        });
    }

    // Blood Covenant
    private static final float COVENANT_SHAKE = 0.012F;

    private static void applyBloodCovenantTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                    float partialTick, float equipProcess) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        poseStack.translate(side * 0.56F, -0.52F + equipProcess * -0.6F, -0.72F);
        poseStack.translate(side * -0.2785682F, 0.18344387F, 0.15731531F);
        poseStack.mulPose(Axis.XP.rotationDegrees(-13.935F));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * 35.3F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(side * -9.785F));

        float used = stack.getUseDuration(player) - (player.getUseItemRemainingTicks() - partialTick + 1.0F);
        float charge = BloodCovenantItem.getChargeProgress((int) used);
        if (charge >= 1.0F) {
            poseStack.translate(Mth.sin(used * 2.7F) * COVENANT_SHAKE, Mth.cos(used * 3.3F) * COVENANT_SHAKE, 0.0F);
        }
        poseStack.translate(0.0F, 0.0F, charge * 0.04F);
        poseStack.scale(1.0F, 1.0F, 1.0F + charge * 0.2F);
        poseStack.mulPose(Axis.YN.rotationDegrees(side * 45.0F));
    }

    @SubscribeEvent
    static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private FirePitchforkItemRenderer renderer;

            @Override
            public FirePitchforkItemRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    Minecraft mc = Minecraft.getInstance();
                    this.renderer = new FirePitchforkItemRenderer(
                            mc.getBlockEntityRenderDispatcher(),
                            mc.getEntityModels());
                }
                return this.renderer;
            }
        }, ItemsRegistry.FIRE_PITCHFORK.get());

        event.registerItem(new IClientItemExtensions() {
            private HellFirePitchforkItemRenderer renderer;

            @Override
            public HellFirePitchforkItemRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    Minecraft mc = Minecraft.getInstance();
                    this.renderer = new HellFirePitchforkItemRenderer(
                            mc.getBlockEntityRenderDispatcher(),
                            mc.getEntityModels());
                }
                return this.renderer;
            }
        }, ItemsRegistry.HELLFIRE_PITCHFORK.get());

        event.registerItem(new IClientItemExtensions() {
            @Override
            public boolean applyForgeHandTransform(PoseStack poseStack, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                                   float partialTick, float equipProcess, float swingProcess) {
                boolean usingHand = (player.getUsedItemHand() == InteractionHand.MAIN_HAND) == (arm == player.getMainArm());
                if (!player.isUsingItem() || player.getUseItemRemainingTicks() <= 0 || !usingHand) return false;
                applyBloodCovenantTransform(poseStack, player, arm, stack, partialTick, equipProcess);
                return true;
            }
        }, ItemsRegistry.BLOOD_COVENANT.get());

        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ACID_STILL;
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ACID_FLOWING;
            }

            @Override
            public @NotNull Vector3f modifyFogColor(@NotNull Camera camera, float partialTick,
                                                    @NotNull ClientLevel level, int renderDistance,
                                                    float darkenWorldAmount,
                                                    @NotNull Vector3f fluidFogColor) {
                return new Vector3f(ACID_FOG_RED, ACID_FOG_GREEN, ACID_FOG_BLUE);
            }

            @Override
            public void modifyFogRender(@NotNull Camera camera, @NotNull FogRenderer.FogMode mode,
                                        float renderDistance, float partialTick,
                                        float nearDistance, float farDistance,
                                        @NotNull FogShape shape) {
                Entity viewer = camera.getEntity();

                if (viewer.isSpectator()) {
                    RenderSystem.setShaderFogStart(ACID_FOG_SPECTATOR_START);
                    RenderSystem.setShaderFogEnd(renderDistance * ACID_FOG_SPECTATOR_SCALE);
                } else if (AcidImmunity.isImmune(viewer)) {
                    RenderSystem.setShaderFogStart(ACID_FOG_IMMUNE_START);
                    RenderSystem.setShaderFogEnd(ACID_FOG_IMMUNE_END);
                } else {
                    RenderSystem.setShaderFogStart(ACID_FOG_START);
                    RenderSystem.setShaderFogEnd(ACID_FOG_END);
                }

                RenderSystem.setShaderFogShape(FogShape.SPHERE);
            }
        }, FluidRegistry.ACID_TYPE.get());
    }

    @SubscribeEvent
    static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.OGRE.get(), OgreRenderer::new);
        event.registerEntityRenderer(EntityRegistry.HELL_OGRE.get(), HellOgreRenderer::new);
        event.registerEntityRenderer(EntityRegistry.IMP.get(), ImpRenderer::new);
        event.registerEntityRenderer(EntityRegistry.MINOTAUR.get(), MinotaurRenderer::new);
        event.registerEntityRenderer(EntityRegistry.RAT.get(), RatRenderer::new);
        event.registerEntityRenderer(EntityRegistry.WATCHER.get(), WatcherRenderer::new);
        event.registerEntityRenderer(EntityRegistry.END_BEETLE.get(), EndBeetleRenderer::new);
        event.registerEntityRenderer(EntityRegistry.CHIMERA.get(), ChimeraRenderer::new);
        event.registerEntityRenderer(EntityRegistry.SOUL_CHIMERA.get(), ChimeraRenderer::new);
        event.registerEntityRenderer(EntityRegistry.CHIMERA_FIREBALL.get(), ChimeraFireballRenderer::new);
        event.registerEntityRenderer(EntityRegistry.CHIMERA_SHIELD_SNAKE.get(), ChimeraShieldSnakeRenderer::new);
        event.registerEntityRenderer(EntityRegistry.FIRE_PITCHFORk_ENTITY.get(), FirePitchforkRenderer::new);
        event.registerEntityRenderer(EntityRegistry.HELLFIRE_PITCHFORK_ENTITY.get(), HellFirePitchforkRenderer::new);
        event.registerEntityRenderer(EntityRegistry.EVIL_EYE_PROJECTILE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(EntityRegistry.TOMAHAWK_PROJECTILE.get(),
                TomahawkRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PURPLE_GRUB.get(), PurpleGrubRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PURPLE_HERALD.get(), PurpleHeraldRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PURPLE_SERAPH.get(), PurpleSeraphRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PURPLE_WORM.get(),
                PurpleWormRenderer::new);
        event.registerEntityRenderer(EntityRegistry.PURPLE_WORM_ARM.get(),
                PurpleWormArmRenderer::new);
        event.registerEntityRenderer(EntityRegistry.ACID_SPLIT.get(),
                AcidSplitRenderer::new);
    }

    @SubscribeEvent
    static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(
                AcidSplitModel.LAYER,
                AcidSplitModel::createLayer);
    }
}