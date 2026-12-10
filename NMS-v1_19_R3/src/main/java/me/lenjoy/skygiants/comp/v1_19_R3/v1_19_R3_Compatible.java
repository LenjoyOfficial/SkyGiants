package me.lenjoy.skygiants.comp.v1_19_R3;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.Map;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.comp.v1_19_R3.beast.CentaurCreeper;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import me.lenjoy.skygiants.util.ArenaUtil;
import me.lenjoy.skygiants.util.Constants;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.WorldBorder;
import org.bukkit.craftbukkit.v1_19_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_19_R3.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_19_R3.entity.CraftIronGolem;
import org.bukkit.craftbukkit.v1_19_R3.entity.CraftMob;
import org.bukkit.craftbukkit.v1_19_R3.inventory.CraftItemStack;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Giant;
import org.bukkit.entity.Guardian;
import org.bukkit.entity.Horse;
import org.bukkit.entity.IronGolem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.entity.Villager;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.RenderType;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMaterial;
import org.mineacademy.fo.remain.CompMetadata;

import lombok.NonNull;
import lombok.SneakyThrows;

public final class v1_19_R3_Compatible extends Compatibility {

	private v1_19_R3_Compatible() {
	}

	// -----------------------------------------------------------------------------------
	// Scoreboard
	// -----------------------------------------------------------------------------------

	@Override
	public void updateHealthDisplay(final Player player, final Arena arena) {
		arena.getScoreboard().getTabHealth().setRenderType(RenderType.INTEGER);
	}

	// -----------------------------------------------------------------------------------
	// World borders
	// -----------------------------------------------------------------------------------

	@Override
	public void setupWorldBorders(final Arena arena) {
		for (final SGTeam team : arena.getSettings().getTeams()) {
			final Location borderCenter = arena.getSettings().getTeamLocation(team, TeamLocationType.BORDER_CENTER);
			final int borderSize = arena.getSettings().getTeamBorderSize(team);
			/*final WorldBorder border = new WorldBorder();

			border.world = ((CraftWorld) arena.getWorld()).getHandle();
			border.setCenter(borderCenter.getX(), borderCenter.getZ());
			// setSize sets the diameter of the border instead of the radius
			border.setSize(borderSize * 2);
			border.setWarningBlocks(0);

			final ClientboundSetBorderCenterPacket setCenter = new ClientboundSetBorderCenterPacket(border);
			final ClientboundSetBorderSizePacket setSize = new ClientboundSetBorderSizePacket(border);

			for (final Player player : arena.getTeamPlayers(team)) {
				final ServerGamePacketListenerImpl connection = ((CraftPlayer) player).getHandle().connection;

				connection.send(setCenter);
				connection.send(setSize);
			}*/

			final WorldBorder border = Bukkit.createWorldBorder();

			border.setCenter(borderCenter);
			border.setSize(borderSize * 2);
			border.setWarningDistance(0);

			final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

			for (final Player player : ingameTeam.getPlayers())
				player.setWorldBorder(border);
		}
	}

	@Override
	public void resetWorldBorders(final Arena arena) {
		for (final Player player : arena.getAllPlayers())
			resetWorldBorderFor(player, arena);
	}

	@Override
	public void resetWorldBorderFor(final Player player, final Arena arena) {
		/*final ClientboundSetBorderCenterPacket resetCenter = resetCenterPackets.getOrPut(arena.getName(),
				new ClientboundSetBorderCenterPacket(((CraftWorld) arena.getWorld()).getHandle().getWorldBorder()));

		final ClientboundSetBorderSizePacket resetSize = resetSizePackets.getOrPut(arena.getName(),
				new ClientboundSetBorderSizePacket(((CraftWorld) arena.getWorld()).getHandle().getWorldBorder()));

		final ServerGamePacketListenerImpl connection = ((CraftPlayer) player).getHandle().connection;

		connection.send(resetCenter);
		connection.send(resetSize);*/

		if (player.getWorld().getName().equals(arena.getWorld().getName()))
			player.setWorldBorder(arena.getWorld().getWorldBorder());
	}

	// -----------------------------------------------------------------------------------
	// Invisibility
	// -----------------------------------------------------------------------------------

	//private final Map<UUID, ClientboundSetEquipmentPacket> hideArmorPackets = new HashMap<>();
	private final Map<EquipmentSlot, ItemStack> hideArmorMap = new HashMap<>() {
		{
			final ItemStack air = CompMaterial.AIR.toItem();

			put(EquipmentSlot.HEAD, air);
			put(EquipmentSlot.CHEST, air);
			put(EquipmentSlot.LEGS, air);
			put(EquipmentSlot.FEET, air);
		}
	};

	@Override
	public void updateInvisibility(final Player player, final Player updated, final boolean showArmor) {
		final EntityEquipment equipment = updated.getEquipment();

		/*if (showArmor) {
			final List<Pair<EquipmentSlot, ItemStack>> slots = Arrays.asList(
					new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(equipment.getHelmet())),
					new Pair<>(EquipmentSlot.CHEST, CraftItemStack.asNMSCopy(equipment.getChestplate())),
					new Pair<>(EquipmentSlot.LEGS, CraftItemStack.asNMSCopy(equipment.getLeggings())),
					new Pair<>(EquipmentSlot.FEET, CraftItemStack.asNMSCopy(equipment.getBoots()))
			);

			final ClientboundSetEquipmentPacket packet = new ClientboundSetEquipmentPacket(updated.getEntityId(), slots);

			hideArmorPackets.remove(updated.getUniqueId());

			((CraftPlayer) player).getHandle().connection.send(packet);

		} else {
			ClientboundSetEquipmentPacket packet = hideArmorPackets.get(updated.getUniqueId());

			// Create and cache a new packet for the player
			if (packet == null) {
				final ItemStack emptyItem = new ItemStack(CraftMagicNumbers.getItem(Material.AIR));
				final List<Pair<EquipmentSlot, ItemStack>> slots = Arrays.asList(
						new Pair<>(EquipmentSlot.HEAD, emptyItem),
						new Pair<>(EquipmentSlot.CHEST, emptyItem),
						new Pair<>(EquipmentSlot.LEGS, emptyItem),
						new Pair<>(EquipmentSlot.FEET, emptyItem)
				);

				packet = new ClientboundSetEquipmentPacket(updated.getEntityId(), slots);
				hideArmorPackets.put(updated.getUniqueId(), packet);
			}

			((CraftPlayer) player).getHandle().connection.send(packet);
		}*/

		if (showArmor) {
			player.sendEquipmentChange(updated, new HashMap<>() {
				{
					put(EquipmentSlot.HEAD, equipment.getHelmet());
					put(EquipmentSlot.CHEST, equipment.getChestplate());
					put(EquipmentSlot.LEGS, equipment.getLeggings());
					put(EquipmentSlot.FEET, equipment.getBoots());
				}
			});

		} else
			player.sendEquipmentChange(updated, hideArmorMap);

		// Hide/show wanted hologram too
		ArenaUtil.updateWantedHologram(player, updated, showArmor);
	}

	// -----------------------------------------------------------------------------------
	// Entities
	// -----------------------------------------------------------------------------------

	private final Map<String, Constructor<? extends PathfinderMob>> beastEntities = new HashMap<>();

	@Override
	public void registerCustomEntities() {
	}

	@Override
	@SneakyThrows
	public void registerBeastEntity(final Beast<?> beast, @NonNull final Class<?> entityClass) {
		final String name = beast.getName();

		Valid.checkBoolean(PathfinderMob.class.isAssignableFrom(entityClass), "Attempt to register non-NMS entity class " + entityClass + " for beast " + name);

		final Class<? extends PathfinderMob> asCreature = entityClass.asSubclass(PathfinderMob.class);
		final Constructor<?> constructor = asCreature.getDeclaredConstructor(Arena.class, Level.class);

		Valid.checkBoolean(Modifier.isPrivate(constructor.getModifiers()), "Constructor of entity class " + entityClass + " must be private!");

		constructor.setAccessible(true);
		beastEntities.put(name, (Constructor<? extends PathfinderMob>) constructor);
	}

	@Override
	public LivingEntity spawnShopVillager(final ArenaTeam team, final Arena arena) {
		final Level world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team.getTeam(), TeamLocationType.SHOP);

		final ShopVillager villager = ShopVillager.createShop(arena, team);
		final Villager bukkit = (Villager) villager.getBukkitEntity();

		villager.absMoveTo(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		team.onShopSpawn(bukkit, arena);

		world.addFreshEntity(villager, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public Giant spawnGiant(final ArenaTeam team, final Arena arena) {
		final Level world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team.getTeam(), TeamLocationType.GIANT);

		final SkyGiant giant = SkyGiant.createGiant(arena, team);
		final Giant bukkit = (Giant) giant.getBukkitEntity();

		giant.absMoveTo(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		team.onGiantSpawn(bukkit, arena);

		world.addFreshEntity(giant, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public Creature spawnBeast(final Beast<?> beast, final Arena arena) {
		Valid.checkBoolean(beastEntities.containsKey(beast.getName()), "Attempt to spawn not registered beast " + beast.getName());

		final Level world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getArenaLocation(ArenaLocationType.BEAST);

		final Constructor<? extends PathfinderMob> spawnBeast = beastEntities.get(beast.getName());
		final PathfinderMob entity = ReflectionUtil.instantiate(spawnBeast, arena, world);
		final Creature bukkit = (Creature) entity.getBukkitEntity();

		entity.absMoveTo(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		beast.prepareEntity(bukkit, arena);

		entity.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
		entity.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0);

		world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public void spawnCentaurCreeper(final Location location) {
		final Level world = ((CraftWorld) location.getWorld()).getHandle();
		final CentaurCreeper creeper = CentaurCreeper.create(world, location);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		creeper.setPowered(true);
		creeper.absMoveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
		creeper.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30);
		creeper.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.3);
		bukkit.setCollidable(false);

		setMaxFuseTicks(bukkit, 15);
		CompMetadata.setTempMetadata(bukkit, Constants.Metadata.BEAST_EXPLOSIVE_TAG, true);

		world.addFreshEntity(creeper, CreatureSpawnEvent.SpawnReason.CUSTOM);
	}

	@Override
	public void clearGoals(final Creature entity) {
		((CraftMob) entity).getHandle().goalSelector.removeAllGoals(goal -> true);
	}

	@Override
	public void addLookGoal(final Creature entity) {
		final Mob handle = ((CraftMob) entity).getHandle();

		handle.goalSelector.addGoal(1, new LookAtPlayingPlayerGoal(handle));
	}

	@Override
	public void turnTowards(final Creature entity, final Entity lookAt) {
		final Mob handle = ((CraftCreature) entity).getHandle();
		final Location eyeLocation = entity.getEyeLocation();
		final Location lookLoc = lookAt instanceof LivingEntity ? ((LivingEntity) lookAt).getEyeLocation() : lookAt.getLocation();

		eyeLocation.setDirection(lookLoc.subtract(eyeLocation).toVector());
		final float yaw = eyeLocation.getYaw();

		handle.setYRot(yaw);
		handle.yBodyRot = yaw;
		handle.yBodyRotO = yaw;
		handle.yHeadRot = yaw;
	}

	@Override
	public void swingGolemArms(final IronGolem golem) {
		final net.minecraft.world.entity.animal.IronGolem handle = ((CraftIronGolem) golem).getHandle();

		handle.level.broadcastEntityEvent(handle, (byte) 4);
	}

	@Override
	public void setLaser(final Guardian guardian, final boolean hasLaser) {
		guardian.setLaser(hasLaser);
	}

	@Override
	public void setMaxFuseTicks(final Creeper creeper, final int fuseTicks) {
		creeper.setMaxFuseTicks(fuseTicks);
	}

	@Override
	public void setStanding(final Horse horse, final boolean standing) {
		horse.setRearing(standing);
	}

	@Override
	public ThrownPotion spawnThrownPotion(final org.bukkit.inventory.ItemStack potion, final Location location) {
		final Level world = ((CraftWorld) location.getWorld()).getHandle();
		final net.minecraft.world.entity.projectile.ThrownPotion entity = new net.minecraft.world.entity.projectile.ThrownPotion(world, location.getX(), location.getY(), location.getZ());

		entity.setItem(CraftItemStack.asNMSCopy(potion));
		world.addFreshEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return (ThrownPotion) entity.getBukkitEntity();
	}

	@Override
	public void setFlying(final Player player, final boolean flying) {
		player.setFlying(flying);
	}

	// -----------------------------------------------------------------------------------
	// Misc
	// -----------------------------------------------------------------------------------

	@Override
	public Color getPotionColor(final PotionEffectType effect) {
		return effect.getColor();
	}

	private final Map<String, SimpleSound> simpleSoundCache = new HashMap<>();

	@Override
	public void playSound(final Player player, final Location location, final String sound) {
		SimpleSound converted = simpleSoundCache.get(sound);

		if (converted == null) {
			converted = new SimpleSound(sound);

			simpleSoundCache.put(sound, converted);
		}

		if (player != null)
			converted.play(player);
		else
			converted.play(location);
	}
}
