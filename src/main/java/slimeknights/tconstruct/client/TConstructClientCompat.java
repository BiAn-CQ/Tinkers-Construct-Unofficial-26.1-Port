package slimeknights.tconstruct.client;

import net.neoforged.neoforge.registries.RegisterEvent;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.registries.NeoForgeClientRegistries;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraft.client.renderer.entity.ItemEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.FishingHookRenderer;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import slimeknights.mantle.client.render.ChannelFluids;
import slimeknights.mantle.client.render.FaucetFluid;
import slimeknights.mantle.client.render.InventoryBlockEntityRenderer;
import slimeknights.mantle.client.render.InventoryRenderState;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.client.model.NativeTinkerItemModel;
import slimeknights.mantle.client.model.FluidContainerModel;
import slimeknights.tconstruct.client.model.NativeModifierModelMapManager;
import slimeknights.tconstruct.client.model.NativeTinkerBlockStateModel;
import slimeknights.tconstruct.library.TinkerItemDisplays;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.client.materials.MaterialTooltipCache;
import slimeknights.tconstruct.library.client.item.ModifiableCrossbowClientExtension;
import slimeknights.tconstruct.library.client.item.ModifiableItemClientExtension;
import slimeknights.tconstruct.library.client.book.content.AbstractMaterialContent;
import slimeknights.tconstruct.library.client.data.ClientDataSerializers;
import slimeknights.tconstruct.library.client.modifiers.ModifierIconManager;
import slimeknights.tconstruct.library.client.particle.AttackParticle;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableCrossbowItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;
import slimeknights.tconstruct.library.utils.HarvestTiers;
import slimeknights.mantle.data.listener.ISafeManagerReloadListener;
import slimeknights.tconstruct.library.utils.DomainDisplayName;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.smeltery.client.screen.AlloyerScreen;
import slimeknights.tconstruct.smeltery.client.screen.HeatingStructureScreen;
import slimeknights.tconstruct.smeltery.client.screen.MelterScreen;
import slimeknights.tconstruct.smeltery.client.screen.SingleItemScreenFactory;
import slimeknights.tconstruct.smeltery.client.render.TankBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.TankInventoryBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.GaugeBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.ProxyTankBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.FaucetBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.ChannelBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.CastingBlockEntityRenderer;
import slimeknights.tconstruct.smeltery.client.render.HeatingStructureBlockEntityRenderer;
import slimeknights.tconstruct.tables.TinkerTables;
import slimeknights.tconstruct.shared.block.entity.TableBlockEntity;
import slimeknights.tconstruct.tables.client.inventory.CraftingStationScreen;
import slimeknights.tconstruct.tables.client.inventory.PartBuilderScreen;
import slimeknights.tconstruct.tables.client.inventory.TinkerChestScreen;
import slimeknights.tconstruct.tables.client.inventory.TinkerStationScreen;
import slimeknights.tconstruct.tables.block.entity.chest.TinkersChestBlockEntity;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.client.CrystalshotRenderer;
import slimeknights.tconstruct.tools.client.FluidEffectProjectileRenderer;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.client.material.ThrownShurikenRenderer;
import slimeknights.tconstruct.tools.client.material.ThrownToolRenderer;
import slimeknights.tconstruct.tools.entity.ModifiableArrow;
import slimeknights.tconstruct.tools.entity.ThrownTool;
import slimeknights.tconstruct.tools.client.ToolContainerScreen;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.block.ClearStainedGlassBlock.GlassColor;
import slimeknights.tconstruct.shared.client.FluidParticle;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import slimeknights.mantle.fluid.texture.FluidTextureManager;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.tools.item.armor.MultilayerArmorItem;
import slimeknights.tconstruct.tools.clientcompat.ShieldBannerModifierSpriteSource;

/** Client registrations retained while the old model integrations are migrated. */
@EventBusSubscriber(modid = TConstruct.MOD_ID, value = Dist.CLIENT)
public final class TConstructClientCompat {
  private TConstructClientCompat() {}

  @SubscribeEvent
  static void initializeClient(FMLClientSetupEvent event) {
    ClientDataSerializers.initialize();
    NativeTinkerItemModel.registerSmallModelContext(TinkerItemDisplays.MELTER);
    NativeTinkerItemModel.registerSmallModelContext(TinkerItemDisplays.CASTING_BASIN);
    NativeTinkerItemModel.registerSmallModelContext(TinkerItemDisplays.CASTING_TABLE);
    // Preserve the upstream world-fluid layer for both source and flowing variants.
    for (var fluid : List.of(TinkerFluids.honey, TinkerFluids.earthSlime, TinkerFluids.skySlime,
        TinkerFluids.enderSlime, TinkerFluids.moltenDiamond, TinkerFluids.moltenEmerald,
        TinkerFluids.moltenGlass, TinkerFluids.liquidSoul, TinkerFluids.moltenSoulsteel,
        TinkerFluids.moltenAmethyst)) {
      FluidTextureManager.registerTranslucent(fluid.getStill());
    }
    // Register book page types and transformers before the first resource
    // reload.  Lazy initialization from the item use path is too late for
    // cached book data and can leave a valid book screen with empty pages.
    TConstructBookCompat.initialize();
    AbstractMaterialContent.registerFallbackPart(TinkerToolParts.fakeIngot);
    AbstractMaterialContent.registerFallbackPart(TinkerToolParts.fakeStorageBlockItem);
  }

  @SubscribeEvent
  static void registerClientExtensions(RegisterClientExtensionsEvent event) {
    Set<Item> specializedArmor = TConstructArmorClientExtensions.register(event);
    DynamicTableParticleExtensions.register(event);

    // NeoForge 26.1 no longer discovers the old per-item initializeClient
    // callback. Register the same extensions centrally so modifiable tools
    // retain Tinkers' first-person bow, crossbow, and throwing animations.
    List<Item> tools = new ArrayList<>();
    List<Item> crossbows = new ArrayList<>();
    BuiltInRegistries.ITEM.forEach(item -> {
      if (item instanceof ModifiableCrossbowItem) {
        crossbows.add(item);
      } else if (item instanceof ModifiableItem || item instanceof ModifiableLauncherItem) {
        tools.add(item);
      }
      if (item instanceof MultilayerArmorItem armor && !specializedArmor.contains(item)) {
        Identifier modelName = armor.getModelName();
        event.registerItem(new AddonMultilayerArmorClientExtension(modelName), item);
      }
    });
    if (!tools.isEmpty()) {
      event.registerItem(ModifiableItemClientExtension.INSTANCE, tools.toArray(Item[]::new));
    }
    if (!crossbows.isEmpty()) {
      event.registerItem(ModifiableCrossbowClientExtension.INSTANCE, crossbows.toArray(Item[]::new));
    }
  }

  @SubscribeEvent
  static void registerClientReloadListeners(AddClientReloadListenersEvent event) {
    // The full TinkerClient class is still staged out of the 26.1 build. Keep
    // this small listener active so native material item models see render
    // information before the model manager bakes them.
    MaterialRenderInfoLoader.init(event);
    event.addListener(TConstruct.getResource("native_modifier_models"), NativeModifierModelMapManager.INSTANCE);
    ModifierIconManager.init(event);
    MaterialTooltipCache.init(event);
    DomainDisplayName.addResourceListener(event);
    FaucetFluid.initialize(event);
    ChannelFluids.initialize(event);
    event.addListener(TConstruct.getResource("harvest_tiers"), HarvestTiers.RELOAD_LISTENER);
    event.addListener(TConstruct.getResource("modifier_client_cache"), (ISafeManagerReloadListener) manager ->
      ModifierManager.INSTANCE.getAllValues().forEach(modifier -> modifier.clearCache(PackType.CLIENT_RESOURCES)));
    event.addListener(TConstruct.getResource("combat_fishing_hook_cache"),
      (ISafeManagerReloadListener) manager -> CombatFishingHookRendererCompat.clearCache());
    event.addListener(TConstruct.getResource("addon_armor_model_cache"),
      (ISafeManagerReloadListener) manager -> AddonMultilayerArmorClientExtension.invalidateAll());
    // Jade 26.1 registers a listener for later changes to its translated-name
    // option, but does not apply the already-loaded value when registering it.
    // Synchronize that value after reload so creative-tab deduplication,
    // regular item tooltips, and custom JEI ingredients share one mod name.
    event.addListener(TConstruct.getResource("jade_mod_name_cache"),
      (ISafeManagerReloadListener) manager -> JadeModNameCacheCompat.synchronize());
  }

  @SubscribeEvent
  static void registerItemModels(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.ITEM_MODEL_TYPE) {
      return;
    }
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("tool"), () -> NativeTinkerItemModel.ToolUnbaked.MAP_CODEC);
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("material"), () -> NativeTinkerItemModel.MaterialUnbaked.MAP_CODEC);
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("material_block"), () -> NativeTinkerItemModel.MaterialBlockUnbaked.MAP_CODEC);
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("tank"), () -> NativeTinkerItemModel.TankUnbaked.MAP_CODEC);
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("overrides"), () -> NativeTinkerItemModel.PropertyOverridesUnbaked.MAP_CODEC);
    event.register(ClientRegistries.ITEM_MODEL_TYPE, TConstruct.getResource("fluid_container"), () -> FluidContainerModel.Unbaked.MAP_CODEC.xmap(value -> value, value -> value));
  }

  @SubscribeEvent
  static void registerBlockStateModels(RegisterEvent event) {
    if (event.getRegistryKey() != NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE) {
      return;
    }
    event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, TConstruct.getResource("tank"), () -> NativeTinkerBlockStateModel.TankUnbaked.MAP_CODEC);
    event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, TConstruct.getResource("fluid_texture"), () -> NativeTinkerBlockStateModel.FluidTextureUnbaked.MAP_CODEC);
    event.register(NeoForgeClientRegistries.Keys.BLOCK_STATE_MODEL_TYPE, TConstruct.getResource("material_block"), () -> NativeTinkerBlockStateModel.MaterialBlockUnbaked.MAP_CODEC);
  }

  @SubscribeEvent
  static void registerParticleFactories(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.PARTICLE_PROVIDER) {
      return;
    }
    event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(TinkerCommons.fluidParticle.get()), () -> new FluidParticle.Factory());
    event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(TinkerTools.hammerAttackParticle.get()), () -> ParticleResources.instantiateSpriteParticleRegistration(TinkerTools.hammerAttackParticle.get(), AttackParticle.Factory::new));
    event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(TinkerTools.axeAttackParticle.get()), () -> ParticleResources.instantiateSpriteParticleRegistration(TinkerTools.axeAttackParticle.get(), AttackParticle.Factory::new));
    event.register(ClientRegistries.PARTICLE_PROVIDER, BuiltInRegistries.PARTICLE_TYPE.getKey(TinkerTools.bonkAttackParticle.get()), () -> ParticleResources.instantiateSpriteParticleRegistration(TinkerTools.bonkAttackParticle.get(), AttackParticle.Factory::new));
  }

  @SubscribeEvent
  static void registerMenuScreens(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.MENU_SCREEN) {
      return;
    }
    registerMenu(event, TinkerSmeltery.melterContainer.get(), MelterScreen::new);
    registerMenu(event, TinkerSmeltery.alloyerContainer.get(), AlloyerScreen::new);
    registerMenu(event, TinkerSmeltery.smelteryContainer.get(), HeatingStructureScreen::new);
    registerMenu(event, TinkerSmeltery.singleItemContainer.get(), new SingleItemScreenFactory());
    registerMenu(event, TinkerTables.craftingStationContainer.get(), CraftingStationScreen::new);
    registerMenu(event, TinkerTables.tinkerStationContainer.get(), TinkerStationScreen::new);
    registerMenu(event, TinkerTables.partBuilderContainer.get(), PartBuilderScreen::new);
    registerMenu(event, TinkerTables.tinkerChestContainer.get(), TinkerChestScreen::new);
    registerMenu(event, TinkerTables.modifierWorktableContainer.get(), slimeknights.tconstruct.tables.client.inventory.ModifierWorktableScreen::new);
    registerMenu(event, TinkerTools.toolContainer.get(), ToolContainerScreen::new);
  }

  @SubscribeEvent
  static void registerBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
    // Connected glass quads carry their own static color, but terrain particles
    // read tint source zero separately from the baked face colors.
    for (GlassColor color : GlassColor.values()) {
      event.register(List.of(state -> 0xFF000000 | color.getColor()),
        TinkerCommons.clearStainedGlass.get(color), TinkerCommons.clearStainedGlassPane.get(color));
    }
    event.register(List.of(new BlockTintSource() {
      @Override
      public int color(BlockState state) {
        return -1;
      }

      @Override
      public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        return blockEntity instanceof TinkersChestBlockEntity chest ? chest.getColor() : -1;
      }
    }), TinkerTables.tinkersChest.get());
  }

  /** Registers custom tint codecs referenced by native 26.1 item definitions. */
  @SubscribeEvent
  static void registerItemTintSources(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.ITEM_TINT_SOURCE_TYPE) {
      return;
    }
    event.register(ClientRegistries.ITEM_TINT_SOURCE_TYPE, TConstruct.getResource("modifier_crystal"), () -> ModifierCrystalTintSource.MAP_CODEC);
  }

  @SubscribeEvent
  static void registerTableRenderers(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.BLOCK_ENTITY_RENDERER) {
      return;
    }
    BlockEntityRendererProvider<TableBlockEntity, InventoryRenderState> renderer = InventoryBlockEntityRenderer::new;
    registerBlockEntity(event, TinkerTables.craftingStationTile.get(), renderer);
    registerBlockEntity(event, TinkerTables.tinkerStationTile.get(), renderer);
    registerBlockEntity(event, TinkerTables.modifierWorktableTile.get(), renderer);
    registerBlockEntity(event, TinkerTables.partBuilderTile.get(), renderer);

    // First native 26.1 smeltery renderer slice. Keep the remaining legacy
    // renderers staged out until each one has an extracted render state.
    registerBlockEntity(event, TinkerSmeltery.tank.get(), TankBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.alloyer.get(), TankBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.fluidCannon.get(), context -> new TankInventoryBlockEntityRenderer<>(context, BlockStateProperties.FACING));
    registerBlockEntity(event, TinkerSmeltery.melter.get(), context -> new TankInventoryBlockEntityRenderer<>(context, BlockStateProperties.HORIZONTAL_FACING));
    registerBlockEntity(event, TinkerSmeltery.castingTank.get(), context -> new TankInventoryBlockEntityRenderer<>(context, BlockStateProperties.HORIZONTAL_FACING));
    registerBlockEntity(event, TinkerSmeltery.gauge.get(), GaugeBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.proxyTank.get(), ProxyTankBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.faucet.get(), FaucetBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.channel.get(), ChannelBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.table.get(), CastingBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.basin.get(), CastingBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.smeltery.get(), HeatingStructureBlockEntityRenderer::new);
    registerBlockEntity(event, TinkerSmeltery.foundry.get(), HeatingStructureBlockEntityRenderer::new);
  }

  @SubscribeEvent
  static void registerArmorLayers(EntityRenderersEvent.AddLayers event) {
    for (PlayerModelType modelType : event.getSkins()) {
      var playerRenderer = event.getPlayerRenderer(modelType);
      if (playerRenderer != null) {
        playerRenderer.addLayer(new TConstructArmorTrimLayer(playerRenderer, event.getEntityModels(), modelType == PlayerModelType.SLIM));
      }

      var mannequinRenderer = event.getMannequinRenderer(modelType);
      if (mannequinRenderer != null) {
        mannequinRenderer.addLayer(new TConstructArmorTrimLayer(mannequinRenderer, event.getEntityModels(), modelType == PlayerModelType.SLIM));
      }
    }
  }

  @SubscribeEvent
  static void registerCrystalshotRenderer(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.ENTITY_RENDERER) {
      return;
    }
    registerEntity(event, TinkerTools.indestructibleItem.get(), ItemEntityRenderer::new);
    registerEntity(event, TinkerTools.crystalshotEntity.get(), CrystalshotRenderer::new);
    registerEntity(event, TinkerTools.fishingHook.get(), CombatFishingHookRendererCompat::new);
    registerEntity(event, TinkerTools.materialArrow.get(), context -> new ThrownToolRenderer<ModifiableArrow>(context));
    registerEntity(event, TinkerTools.thrownShuriken.get(), ThrownShurikenRenderer::new);
    registerEntity(event, TinkerTools.thrownTool.get(), context -> new ThrownToolRenderer<ThrownTool>(context));
    registerEntity(event, TinkerModifiers.fluidSpitEntity.get(), FluidEffectProjectileRenderer::new);
    registerEntity(event, TinkerModifiers.fireball.get(), context -> new ThrownItemRenderer<>(context, 0.75f, true));
  }

  @SubscribeEvent
  static void registerSpriteSourceTypes(RegisterEvent event) {
    if (event.getRegistryKey() != ClientRegistries.SPRITE_SOURCE_TYPE) {
      return;
    }
    ShieldBannerModifierSpriteSource.register(event);
    event.register(ClientRegistries.SPRITE_SOURCE_TYPE, TConstruct.getResource("opaque_block"), () -> slimeknights.tconstruct.client.model.OpaqueBlockSpriteSource.CODEC);
  }

  static <E extends Entity> void registerEntity(RegisterEvent event, EntityType<? extends E> type, EntityRendererProvider<E> provider) {
    event.register(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), () -> provider);
  }

  private static <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntity(
      RegisterEvent event, BlockEntityType<? extends T> type, BlockEntityRendererProvider<T,S> provider) {
    event.register(ClientRegistries.BLOCK_ENTITY_RENDERER, BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
      () -> (BlockEntityRendererProvider<T,S>) provider::create);
  }

  private static <T extends AbstractContainerMenu,S extends Screen & MenuAccess<T>> void registerMenu(
      RegisterEvent event, MenuType<?> type, MenuScreens.ScreenConstructor<T,S> constructor) {
    event.register(ClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(type), () -> constructor);
  }

}
