package ganymedes01.etfuturum.mixinplugin;

import com.gtnewhorizon.gtnhmixins.IEarlyMixinLoader;
import cpw.mods.fml.relauncher.IFMLLoadingPlugin;
import ganymedes01.etfuturum.Tags;
import ganymedes01.etfuturum.compat.CompatMisc;
import ganymedes01.etfuturum.configuration.ConfigBase;
import ganymedes01.etfuturum.configuration.configs.*;
import ganymedes01.etfuturum.lib.Reference;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.launchwrapper.Launch;
import org.spongepowered.asm.mixin.MixinEnvironment;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.Set;

@IFMLLoadingPlugin.Name("EtFuturumEarlyMixins")
@IFMLLoadingPlugin.MCVersion("1.7.10")
public class EtFuturumEarlyMixins implements IFMLLoadingPlugin, IEarlyMixinLoader {

	public static final MixinEnvironment.Side side = MixinEnvironment.getCurrentEnvironment().getSide();

	public void initConfigs() {
		final String configDir = "config" + File.separator + Tags.MOD_ID;

//	  File from before Et Futurum Requiem (Not in a subdirectory)
		File olderFile = new File(Launch.minecraftHome, "config" + File.separator + "etfuturum.cfg");
//	  File from before Et Futurum Requiem 2.2.2
		File oldFile = new File(Launch.minecraftHome, configDir + File.separator + "etfuturum.cfg");

		oldFile.getParentFile().mkdirs();
		if (olderFile.exists()) {
			try {
				Files.copy(olderFile.toPath(), oldFile.toPath());
			} catch (Exception e) {
				e.printStackTrace();
			}
			olderFile.delete();
			Reference.launchConfigWarning = true;
		}

		if (oldFile.exists()) {
			Reference.launchConfigWarning = true;
		}

		ConfigBase.initializeConfigs();

//	  if(oldFile.exists()) {
//		  ConfigBase.loadBaseConfig(oldFile);
//	  }

		CompatMisc.doLwjgl3ifyCompat();
	}

	@Override
	public String getMixinConfig() {
		return "mixins." + Tags.MOD_ID + ".early.json";
	}

	@Override
	public List<String> getMixins(Set<String> loadedCoreMods) {

		initConfigs();

		List<String> mixins = new ObjectArrayList<>();

		mixins.add("spawner.MixinTileEntityMobSpawner");
		mixins.add("cartography.MixinMapData");
        mixins.add("cartography.MixinItemMap");
        mixins.add("cartography.MixinRecipesMapExtending");

		// Pass 32c: explicit modern single/left/right chest relationships. Runtime methods
		// self-gate on enableModernMapParityBlocks so disabling the parity layer preserves 1.7 behavior.
		mixins.add("chestpairing.MixinTileEntity");
        mixins.add("extendedheight.MixinChunkInventoryOwner");
		mixins.add("chestpairing.MixinTileEntityChest");
		mixins.add("chestpairing.MixinBlockChest");
		mixins.add("chestpairing.MixinItemBlock");

		// Pass 35: vanilla Command Block keeps its 1.7 powered metadata and command execution,
		// while a tiny TE extension stores modern facing/conditional visual state.
		mixins.add("commandblockstate.MixinTileEntityCommandBlock");
		mixins.add("commandblockstate.MixinBlockCommandBlock");

        mixins.add("containedwater.MixinAnvilChunkLoader");
        mixins.add("containedwater.MixinWorld");
        mixins.add("containedwater.MixinWorldServer");
        mixins.add("containedwater.MixinChunkCache");
        mixins.add("containedwater.MixinBlockLiquid");
        mixins.add("containedwater.MixinBlockDynamicLiquid");
        mixins.add("containedwater.MixinBlockFire");
        mixins.add("containedwater.MixinExplosion");
        mixins.add("containedwater.MixinTileEntityPiston");
        if (!ConfigMixins.betterPistons) mixins.add("containedwater.MixinBlockPistonBase");
        mixins.add("containedwater.MixinEntity");
        mixins.add("containedwater.MixinEntityLivingBase");
        mixins.add("containedwater.MixinItemBucket");
        mixins.add("containedwater.MixinItemInWorldManager");
        if (side == MixinEnvironment.Side.CLIENT) {
            mixins.add("containedwater.client.MixinRenderBlocks");
            mixins.add("containedwater.client.MixinWorldRenderer");
            mixins.add("containedwater.client.MixinActiveRenderInfo");
            mixins.add("containedwater.client.MixinPlayerControllerMP");
        }

		// Pass 36: reuse 1.7 lightning while applying the modern IDegradable copper-cleaning walk.
		mixins.add("copperlifecycle.MixinEntityLightningBolt");

		if (ConfigMixins.endPortalFix) {
			mixins.add("endportal.MixinBlockEndPortal");
		}

		if (ConfigMixins.fenceWallConnectFix) {
			mixins.add("fencewallconnect.MixinBlockWall");
			mixins.add("fencewallconnect.MixinBlockFence");
		}

		if (side == MixinEnvironment.Side.CLIENT && ConfigBlocksItems.enableNewBoats) {
			mixins.add("boatcamera.client.MixinEntity");
		}

		if (ConfigMixins.stepHeightFix) {
			mixins.add("stepfix.MixinEntity");
		}

		if (ConfigWorld.endFlashes && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("endflashes.client.MixinEntityRenderer");
			mixins.add("endflashes.client.MixinRenderGlobal");
		}

		if (ConfigMixins.enableSpectatorMode) {
			mixins.add("spectator.MixinGameType");
			mixins.add("spectator.MixinEntity");
			mixins.add("spectator.MixinEntityLivingBase");
			mixins.add("spectator.MixinWorld");
			mixins.add("spectator.MixinWorldServer");
			mixins.add("spectator.MixinEntityPlayer");
			mixins.add("spectator.MixinNetHandlerPlayServer");
			mixins.add("spectator.MixinInventoryPlayer");
			mixins.add("spectator.MixinContainerChest");
			mixins.add("spectator.MixinSlot");
			mixins.add("spectator.MixinCommandGameMode");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("spectator.client.MixinEntityRenderer");
				mixins.add("spectator.client.MixinEntity");
				mixins.add("spectator.client.MixinEntityPlayer");
				mixins.add("spectator.client.MixinWorldRenderer");
			}
		}

		if (ConfigMixins.avoidDroppingItemsWhenClosing) {
			mixins.add("closedrops.MixinEntityPlayerMP");
		}
        
		if (ConfigMixins.enableElytra) {
			mixins.add("backlytra.MixinEntityPlayer");
			mixins.add("backlytra.MixinEntityLivingBase");
			mixins.add("backlytra.MixinNetHandlerPlayServer");
			mixins.add("backlytra.MixinEntityTrackerEntry");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("backlytra.client.MixinAbstractClientPlayer");
				mixins.add("backlytra.client.MixinEntityPlayerSP");
				mixins.add("backlytra.client.MixinRenderPlayer");
				mixins.add("backlytra.client.MixinModelBiped");
				mixins.add("backlytra.client.MixinEntityRenderer");
			}
		}

		if (ConfigMixins.enableDoWeatherCycle) {
			mixins.add("doweathercycle.MixinCommandHandler");
			mixins.add("doweathercycle.MixinWorldInfo");
		}

		if (ConfigMixins.enableRandomTickSpeed) {
			mixins.add("randomtickspeed.MixinWorldServer");
			mixins.add("randomtickspeed.MixinGameRules");
		}

		if (ConfigMixins.creativeFlightSpeedModifier > 1 || ConfigTweaks.creativeFlightVerticalModifier > 1) {
			mixins.add("flyspeed.MixinEntityPlayer");
		}

		if (ConfigMixins.bouncyBeds) {
			mixins.add("bouncybeds.MixinBlockBed");
		}
		mixins.add("bedexit.MixinEntityPlayer");
		mixins.add("bedexit.MixinS0APacketUseBed");

		if (ConfigMixins.newHurtSounds) {
			mixins.add("sounds.MixinEntityPlayer");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("sounds.client.MixinEntityClientPlayerMP");
			}
		}

		if (ConfigMixins.newMobSounds) {
			mixins.add("sounds.MixinEntitySnowman");
			mixins.add("sounds.MixinEntitySkeleton");
			mixins.add("sounds.MixinEntitySquid");
			mixins.add("sounds.MixinEntityWitch");
		}

		if (ConfigMixins.modernSkeletonBehavior) {
			mixins.add("skeleton.MixinEntitySkeleton");

			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("skeleton.client.MixinEntityLivingBase");
				mixins.add("skeleton.client.MixinModelSkeleton");
			}
		}

		if (ConfigMixins.modernZombieBehavior) {
			mixins.add("zombie.MixinEntityZombie");
		}

		if (ConfigMixins.floorCeilingButtons) {
			mixins.add("floorceilbutton.MixinBlockButton");
		}

		if (ConfigMixins.newEnderEyeSounds) {
			mixins.add("sounds.MixinItemEnderEye");
			mixins.add("sounds.MixinEntityEnderEye");
		}

		if (ConfigMixins.newEnchantingSounds) {
			mixins.add("sounds.MixinContainerEnchantment");
		}

		if (ConfigMixins.newFishingRodSounds) {
			mixins.add("sounds.MixinItemFishingRod");
		}

		if (ConfigMixins.newBeaconSounds) {
			mixins.add("sounds.MixinTileEntityBeacon");
		}

		if (ConfigMixins.hoeTilling) {
			mixins.add("sounds.MixinItemHoe");
		}

		if (ConfigMixins.enableObservers) {
			mixins.add("observer.MixinWorld");
			mixins.add("observer.MixinWorldServer");
			mixins.add("observer.MixinChunk");
		}

		if (ConfigMixins.arrowFallingFix) {
			mixins.add("fallingarrowfix.MixinEntityArrow");
		}

		if (ConfigMixins.blockHopperInteraction) {
			mixins.add("blockinventories.MixinTileEntityHopper");
		}

		if (ConfigMixins.collidedThrowableFix) {
			mixins.add("projectilecollidefix.MixinEntityThrowable");
		}

		if (ConfigMixins.postTreeGenEvent && ConfigEntities.enableBees) {
			mixins.add("posttreegen.MixinWorldGenAbstractTree");
		}

		if (ConfigMixins.ladderTrapdoors) {
			mixins.add("laddertrapdoors.MixinBlockLadder");
			mixins.add("laddertrapdoors.MixinBlockTrapdoor");
		}

		if (ConfigMixins.betterPistons) {
			mixins.add("backinslime.MixinBlockPistonBase");
		}

		if (ConfigMixins.soulFire) {
			mixins.add("soulfire.MixinBlockFire");
			if(loadedCoreMods.stream().anyMatch(name -> name.contains("rple"))) { //RPLE compat
				mixins.add("soulfire.MixinBlockFireRPLE");
			}
			mixins.add("soulfire.MixinEntity");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("soulfire.MixinRenderBlocks");
			}
		}

		if (ConfigMixins.hideSingleLevelEnchants) {
			mixins.add("singlelevel.MixinEnchantment");
		}

		if (ConfigMixins.fireproofItems) {
			mixins.add("uninflammableitem.MixinEntityItem");
		}
        
    if (ConfigMixins.enableJumpClimbing)
    {
      mixins.add("isLadderFix.MixinEntityLivingBase");
    }
        

		if (ConfigMixins.adjustedLiquidPhysics) {
			mixins.add("liquidphysics.MixinEntity");
			mixins.add("liquidphysics.MixinWorld");
			mixins.add("liquidphysics.MixinBlockLiquid");
		}

		if (ConfigMixins.liquidItemFloat) {
			mixins.add("liquidphysics.MixinEntityItem");
		}

		if (false) { //Does not work for some reason, investigate in 2.6.1
			mixins.add("darkspawns.MixinEntityMob");
		}

		if (side == MixinEnvironment.Side.CLIENT) {
            mixins.add("fmlicon.client.MixinServerListEntryNormal");
            mixins.add("bookinput.client.MixinGuiScreenBook");
            mixins.add("armortrim.client.MixinArmorLayers");
            mixins.add("armortrim.client.MixinTrimIcons");
			if (ConfigMixins.dustUnderFallingBlocks) {
				mixins.add("blockfallingparticles.client.MixinBlockFalling");
			}

			if (ConfigMixins.adjustedAttenuation) {
				mixins.add("sounds.client.MixinSoundManager_Attenuation");
			}

			if (ConfigMixins.boundedBlockBreakingParticles) {
				mixins.add("boundedparticles.client.MixinEffectRenderer");
			}

			if (ConfigMixins.furnaceCrackle) {
				mixins.add("sounds.client.MixinBlockFurnace");
			}

			if (ConfigEnchantsPotions.enableSwiftSneak) {
				mixins.add("swiftsneak.client.MixinMovementInputFromOptions");
			}

			if (ConfigMixins.flowerPotFixes) {
				mixins.add("flowerpotfix.client.MixinRenderBlocks");
			}

			if (ConfigMixins.colorGrassBlockItemSides) {
				mixins.add("coloredgrassitem.client.MixinRenderBlocks");
			}

			if (ConfigMixins.worldSaveThumbnails) {
				mixins.add("worldthumbnail.client.MixinGuiSelectWorld");
				mixins.add("worldthumbnail.client.MixinGuiSelectWorldList");
			}

			if (ConfigMixins.modernLoadingScreen) {
				mixins.add("worldthumbnail.client.MixinLoadingScreenRenderer");
				mixins.add("worldthumbnail.client.MixinGuiDownloadTerrain");
				mixins.add("worldthumbnail.client.MixinMinecraft_LoadingBridge");
				mixins.add("worldthumbnail.MixinMinecraftServer");
				mixins.add("worldthumbnail.MixinChunkProviderServer");
				mixins.add("worldthumbnail.MixinChunkProviderGenerate");
				mixins.add("worldthumbnail.MixinChunkProviderHell");
				mixins.add("worldthumbnail.MixinChunkProviderEnd");
			}

			if(ConfigSounds.newBlockSounds) {
				mixins.add("sounds.client.MixinBlockStepSounds");
			}
			
			mixins.add("spawner.client.MixinTileEntityMobSpawnerRenderer");
			mixins.add("client.MixinRendererLivingEntity");
			mixins.add("items.MixinRenderBiped");
			mixins.add("items.MixinRenderPlayer");
		}

		if (ConfigMixins.thinPanes) {
			mixins.add("thinpanes.MixinBlockPane");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("thinpanes.MixinRenderBlocks");
			}
		}

		if (ConfigMixins.enablePlayersSleepingPecentageGamerule) {
			mixins.add("playerssleepingpercentage.MixinWorldServer");
		}

		if (ConfigEntities.enableFoxes) {
			mixins.add("foxes.MixinEntityLivingBase");
			mixins.add("foxes.MixinEntityWolf");
		}

		if (ConfigEntities.enableGoats && side == MixinEnvironment.Side.CLIENT) {
			mixins.add("goats.client.MixinItemRenderer");
			mixins.add("goats.client.MixinModelBiped");
		}

		mixins.add("items.MixinItemSkull");
		if (side == MixinEnvironment.Side.CLIENT) {
			mixins.add("items.MixinItemSkullClient");
		}
		mixins.add("blocks.MixinTileEntitySkull");

        mixins.add("movement.MixinEntityPlayer");
        mixins.add("movement.MixinEntity");
        mixins.add("movement.MixinItem");
        mixins.add("movement.MixinEntityLivingBase");
        mixins.add("movement.MixinNetHandlerPlayServer");
        mixins.add("movement.MixinWorld");
        if (side == MixinEnvironment.Side.CLIENT) {
            mixins.add("movement.client.MixinActiveRenderInfo");
            mixins.add("movement.client.MixinEntityPlayerSP");
            mixins.add("movement.client.MixinEntityPlayer");
            mixins.add("movement.client.MixinEntityOtherPlayerMP");
            mixins.add("movement.client.MixinEntityRenderer");
            mixins.add("movement.client.MixinItemRenderer");
            mixins.add("movement.client.MixinRenderPlayer");
            mixins.add("movement.client.MixinModelBiped");
        }

        mixins.add("profile.MixinHandshakeCodec");
        mixins.add("profile.MixinHandshakeHandler");
        if (side == MixinEnvironment.Side.CLIENT) {
            mixins.add("profile.client.MixinNetworkDispatcher");
            mixins.add("profile.client.MixinMinecraft");
            mixins.add("profile.client.MixinChunk");
        }

		if (!ConfigMapCompatibility.isEnabled()) {
			mixins.add("geninfo.MixinChunkProviderServer");
			mixins.add("deepslateores.MixinChunk");
		}

		// Clients load both protocol capabilities at startup; runtime gates select the server profile.
        // Dedicated servers retain their configured engine selection.
		if (ConfigMapCompatibility.importedEarthMode || side == MixinEnvironment.Side.CLIENT) {
            mixins.add("imported.MixinChunkProviderServer");
            mixins.add("imported.MixinWorld");
			mixins.add("imported.MixinBiomeGenBase");
			mixins.add("imported.MixinWorldProvider");
            mixins.add("imported.MixinVillageGround");
            mixins.add("imported.MixinScatteredFeatureGround");
			if (side == MixinEnvironment.Side.CLIENT) {
                mixins.add("imported.client.MixinWorldProvider");
                mixins.add("imported.client.MixinBlockLiquid");
                mixins.add("imported.client.MixinRenderBlocks");
            }
		}
		if ((ConfigWorld.extendedWorldHeight && ConfigMapCompatibility.allowsExtendedHeight()) || side == MixinEnvironment.Side.CLIENT) {
			mixins.add("extendedheight.MixinMinecraftServer");
			mixins.add("extendedheight.MixinNetHandlerHeight");
			mixins.add("extendedheight.MixinWorldProvider");
			mixins.add("extendedheight.MixinWorld");
			mixins.add("extendedheight.MixinChunk");
			mixins.add("extendedheight.MixinChunkCache");
			mixins.add("extendedheight.MixinAnvilChunkLoader");
			mixins.add("extendedheight.MixinS21PacketChunkData");
			mixins.add("extendedheight.MixinS26PacketMapChunkBulk");
			mixins.add("extendedheight.MixinC07PacketPlayerDigging");
			mixins.add("extendedheight.MixinC08PacketPlayerBlockPlacement");
			mixins.add("extendedheight.MixinS23PacketBlockChange");
            mixins.add("extendedheight.MixinS28PacketEffect");
			mixins.add("extendedheight.MixinItemBlock");
			mixins.add("extendedheight.MixinEntityPlayerMP");
			mixins.add("extendedheight.MixinPlayerInstance");
			if (side == MixinEnvironment.Side.CLIENT) {
				mixins.add("extendedheight.MixinIntegratedServer");
				// Celeritas replaces the legacy RenderGlobal chunk grid and intentionally
				// reduces its allocation constant from 16 to 1. Do not compete for
				// the same @ModifyConstant target (Angelica 2.2.14, priority 900):
				// let Celeritas own rendering and report EFR's 384 block height.
				// Resource lookup avoids initializing Angelica classes while loading mixins.
				boolean celeritasPresent = Launch.classLoader.getResource(
					"com/gtnewhorizons/angelica/rendering/celeritas/CeleritasWorldRenderer.class") != null;
				if (celeritasPresent) {
					mixins.add("extendedheight.client.MixinAngelicaCeleritasWorldRenderer");
                    // Celeritas' reported height is only one of its bounds.
                    // Its own section manager, section-clone reader, and lighting
                    // view also hardcode the vanilla 0..255 column. Keep these
                    // optional Angelica-only mixins paired with the height getter.
                    mixins.add("extendedheight.client.MixinAngelicaRenderSectionManager");
                    mixins.add("extendedheight.client.MixinAngelicaClonedChunkSection");
                    mixins.add("extendedheight.client.MixinAngelicaWorldSlice");
				} else {
					mixins.add("extendedheight.client.MixinRenderGlobal");
				}
				mixins.add("extendedheight.client.MixinWorldClient");
				mixins.add("extendedheight.client.MixinNetHandlerPlayClient");
			} else {
				mixins.add("extendedheight.MixinDedicatedServer");
			}
		}

		// P006: modern Overworld vertical-reference architecture. This is deliberately a separate
		// opt-in group from the 384-block engine foundation so extended height can be validated or
		// used independently while the modern terrain generator is developed.
		if (ConfigWorld.extendedWorldHeight && ConfigWorld.modernOverworldGeneration && !ConfigMapCompatibility.isEnabled()) {
			mixins.add("modernoverworld.MixinWorldProvider");
			mixins.add("modernoverworld.MixinChunkProviderGenerate");
			mixins.add("modernoverworld.MixinMapGenScatteredFeatureStart");
			mixins.add("modernoverworld.MixinBiomeDecorator");
			mixins.add("modernoverworld.MixinBiomeGenHills");
			mixins.add("modernoverworld.MixinWorldGenMinable");
		}

		return mixins;
	}

	@Override
	public String[] getASMTransformerClass() {
        return new String[] {"ganymedes01.etfuturum.core.transformers.CrucibleInteractionHeightTransformer", "ganymedes01.etfuturum.core.transformers.CrucibleInventoryOwnerTransformer"};
	}

	@Override
	public String getModContainerClass() {
		return null;
	}

	@Override
	public String getSetupClass() {
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {

	}

	@Override
	public String getAccessTransformerClass() {
		return null;
	}
}
