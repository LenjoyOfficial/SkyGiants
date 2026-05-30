package me.lenjoy.skygiants.comp.v1_8_R3;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import me.lenjoy.skygiants.beast.Beast;
import me.lenjoy.skygiants.comp.Compatibility;
import me.lenjoy.skygiants.comp.v1_8_R3.beast.CentaurCreeper;
import me.lenjoy.skygiants.model.Arena;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.ArenaTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.settings.Messages;
import me.lenjoy.skygiants.util.ArenaUtil;
import me.lenjoy.skygiants.util.Constants;
import net.minecraft.server.v1_8_R3.EntityCreature;
import net.minecraft.server.v1_8_R3.EntityGuardian;
import net.minecraft.server.v1_8_R3.EntityInsentient;
import net.minecraft.server.v1_8_R3.EntityIronGolem;
import net.minecraft.server.v1_8_R3.EntityPotion;
import net.minecraft.server.v1_8_R3.EntityTypes;
import net.minecraft.server.v1_8_R3.GenericAttributes;
import net.minecraft.server.v1_8_R3.IScoreboardCriteria;
import net.minecraft.server.v1_8_R3.ItemStack;
import net.minecraft.server.v1_8_R3.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_8_R3.PacketPlayOutScoreboardObjective;
import net.minecraft.server.v1_8_R3.PacketPlayOutWorldBorder;
import net.minecraft.server.v1_8_R3.PathfinderGoalSelector;
import net.minecraft.server.v1_8_R3.World;
import net.minecraft.server.v1_8_R3.WorldBorder;
import net.minecraft.server.v1_8_R3.WorldServer;
import org.apache.commons.lang.StringUtils;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.craftbukkit.v1_8_R3.CraftWorld;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftGuardian;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftHorse;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftIronGolem;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_8_R3.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_8_R3.potion.CraftPotionEffectType;
import org.bukkit.craftbukkit.v1_8_R3.util.CraftMagicNumbers;
import org.bukkit.entity.ArmorStand;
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
import org.bukkit.potion.PotionEffectType;
import org.mineacademy.fo.ReflectionUtil;
import org.mineacademy.fo.Valid;
import org.mineacademy.fo.collection.StrictMap;
import org.mineacademy.fo.model.Replacer;
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMetadata;
import org.mineacademy.fo.remain.Remain;
import org.mineacademy.fo.remain.nbt.NBTEntity;

import lombok.NonNull;
import lombok.SneakyThrows;

public final class v1_8_R3_Compatible extends Compatibility {

	private v1_8_R3_Compatible() {

	}

	// -----------------------------------------------------------------------------------
	// Scoreboard
	// -----------------------------------------------------------------------------------

	@Override
	public void updateHealthDisplay(final Player player, final Arena arena) {
		final PacketPlayOutScoreboardObjective packet = new PacketPlayOutScoreboardObjective();

		ReflectionUtil.setDeclaredField(packet, String.class, 0, Constants.Scoreboard.TAB_HEALTH_OBJECTIVE);
		ReflectionUtil.setDeclaredField(packet, String.class, 1, "");
		ReflectionUtil.setDeclaredField(packet, IScoreboardCriteria.EnumScoreboardHealthDisplay.class, 0, IScoreboardCriteria.EnumScoreboardHealthDisplay.INTEGER);
		ReflectionUtil.setDeclaredField(packet, int.class, 0, 2);

		((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
	}

	// -----------------------------------------------------------------------------------
	// World borders
	// -----------------------------------------------------------------------------------

	private final StrictMap<String, PacketPlayOutWorldBorder> resetCenterPackets = new StrictMap<>();
	private final StrictMap<String, PacketPlayOutWorldBorder> resetSizePackets = new StrictMap<>();

	@Override
	public void setupWorldBorders(final Arena arena) {
		for (final ArenaTeam team : arena.getSettings().getTeams()) {
			final Location borderCenter = arena.getSettings().getTeamLocation(team, TeamLocationType.BORDER_CENTER);
			final int borderSize = arena.getSettings().getTeamBorderSize(team);
			final WorldBorder border = new WorldBorder();

			border.world = ((CraftWorld) arena.getWorld()).getHandle();
			border.setCenter(borderCenter.getX(), borderCenter.getZ());
			// setSize sets the diameter of the border instead of the radius
			border.setSize(borderSize * 2);
			border.setWarningDistance(0);

			final PacketPlayOutWorldBorder setCenter = new PacketPlayOutWorldBorder(border, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER);
			final PacketPlayOutWorldBorder setSize = new PacketPlayOutWorldBorder(border, PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE);

			for (final Player player : arena.getTeamPlayers(team)) {
				((CraftPlayer) player).getHandle().playerConnection.sendPacket(setCenter);
				((CraftPlayer) player).getHandle().playerConnection.sendPacket(setSize);
			}
		}
	}

	@Override
	public void resetWorldBorders(final Arena arena) {
		for (final Player player : arena.getAllPlayers())
			resetWorldBorderFor(player, arena);
	}

	@Override
	public void resetWorldBorderFor(final Player player, final Arena arena) {
		final PacketPlayOutWorldBorder resetCenter = resetCenterPackets.getOrPut(arena.getName(),
				new PacketPlayOutWorldBorder(((CraftWorld) arena.getWorld()).getHandle().getWorldBorder(), PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_CENTER));

		final PacketPlayOutWorldBorder resetSize = resetSizePackets.getOrPut(arena.getName(),
				new PacketPlayOutWorldBorder(((CraftWorld) arena.getWorld()).getHandle().getWorldBorder(), PacketPlayOutWorldBorder.EnumWorldBorderAction.SET_SIZE));

		((CraftPlayer) player).getHandle().playerConnection.sendPacket(resetCenter);
		((CraftPlayer) player).getHandle().playerConnection.sendPacket(resetSize);
	}

	// -----------------------------------------------------------------------------------
	// Invisibility
	// -----------------------------------------------------------------------------------

	private final Map<UUID, Collection<PacketPlayOutEntityEquipment>> hideArmorPackets = new HashMap<>();

	@Override
	public void updateInvisibility(final Player player, final Player updated, final boolean showArmor) {
		final EntityEquipment equipment = updated.getEquipment();
		final int updatedId = updated.getEntityId();

		if (showArmor) {
			final Collection<PacketPlayOutEntityEquipment> packets = new HashSet<>();

			packets.add(new PacketPlayOutEntityEquipment(updatedId, 4, CraftItemStack.asNMSCopy(equipment.getHelmet())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, 3, CraftItemStack.asNMSCopy(equipment.getChestplate())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, 2, CraftItemStack.asNMSCopy(equipment.getLeggings())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, 1, CraftItemStack.asNMSCopy(equipment.getBoots())));

			hideArmorPackets.remove(updated.getUniqueId());

			for (final PacketPlayOutEntityEquipment packet : packets)
				((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);

		} else {
			Collection<PacketPlayOutEntityEquipment> packets = hideArmorPackets.get(updated.getUniqueId());

			// Create and cache a new packet for the player
			if (packets == null) {
				final ItemStack emptyItem = new ItemStack(CraftMagicNumbers.getItem(Material.AIR));

				packets = new HashSet<>();
				packets.add(new PacketPlayOutEntityEquipment(updatedId, 4, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, 3, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, 2, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, 1, emptyItem));

				hideArmorPackets.put(updated.getUniqueId(), packets);
			}

			for (final PacketPlayOutEntityEquipment packet : packets)
				((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);
		}

		// Hide/show wanted hologram too
		ArenaUtil.updateWantedHologram(player, updated, showArmor);
	}

	// -----------------------------------------------------------------------------------
	// Entities
	// -----------------------------------------------------------------------------------

	private static final Integer VILLAGER_ID = 120;
	private static final Integer GIANT_ID = 53;
	private static final Integer CREEPER_ID = 50;

	private static final Field MAP_1_FIELD = ReflectionUtil.getDeclaredField(EntityTypes.class, Map.class, 0);
	private static final Field MAP_2_FIELD = ReflectionUtil.getDeclaredField(EntityTypes.class, Map.class, 1);
	private static final Field MAP_4_FIELD = ReflectionUtil.getDeclaredField(EntityTypes.class, Map.class, 3);
	private static final Field MAP_5_FIELD = ReflectionUtil.getDeclaredField(EntityTypes.class, Map.class, 4);
	private static final Method REGISTER_METHOD = ReflectionUtil.getDeclaredMethod(EntityTypes.class, "a", Class.class, String.class, int.class);

	private final Map<String, Constructor<? extends EntityCreature>> beastEntities = new HashMap<>();

	@Override
	public void registerCustomEntities() {
		registerEntity(ShopVillager.class, "ShopVillager", VILLAGER_ID);
		registerEntity(SkyGiant.class, "SkyGiant", GIANT_ID);
		registerEntity(CentaurCreeper.class, "CentaurCreeper", CREEPER_ID);
	}

	@Override
	@SneakyThrows
	public void registerBeastEntity(final Beast<?> beast, @NonNull final Class<?> entityClass) {
		final String name = beast.getName();

		Valid.checkBoolean(EntityCreature.class.isAssignableFrom(entityClass), "Attempt to register non-NMS entity class " + entityClass + " for beast " + name);

		final Class<? extends EntityCreature> asCreature = entityClass.asSubclass(EntityCreature.class);
		final Constructor<?> constructor = asCreature.getDeclaredConstructor(Arena.class, World.class);

		Valid.checkBoolean(Modifier.isPrivate(constructor.getModifiers()), "Constructor of entity class " + entityClass + " must be private!");

		// Register the beast into NMS
		registerEntity(asCreature, beast.getName(), beast.getType().getTypeId());

		constructor.setAccessible(true);
		beastEntities.put(name, (Constructor<? extends EntityCreature>) constructor);
	}

	/*
	 * Registers the entity class into NMS
	 */
	private void registerEntity(final Class<? extends net.minecraft.server.v1_8_R3.Entity> nmsClass, final String name, final int id) {
		final Map<String, Class<?>> map1 = (Map<String, Class<?>>) ReflectionUtil.getFieldContent(MAP_1_FIELD, (Object) null);
		final Map<Integer, Class<?>> map2 = (Map<Integer, Class<?>>) ReflectionUtil.getFieldContent(MAP_2_FIELD, (Object) null);
		final Map<Class<?>, Integer> map4 = (Map<Class<?>, Integer>) ReflectionUtil.getFieldContent(MAP_4_FIELD, (Object) null);
		final Map<String, Integer> map5 = (Map<String, Integer>) ReflectionUtil.getFieldContent(MAP_5_FIELD, (Object) null);

		map1.put(name, nmsClass);
		map2.put(id, nmsClass);
		map4.put(nmsClass, id);
		map5.put(name, id);
	}

	@Override
	public LivingEntity spawnShopVillager(final ArenaTeam team, final Arena arena) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team, TeamLocationType.SHOP);

		final ShopVillager villager = ShopVillager.spawnShop(arena, team);
		final Villager bukkit = (Villager) villager.getBukkitEntity();

		villager.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		team.onShopSpawn(bukkit, arena);

		world.addEntity(villager, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public Giant spawnGiant(final ArenaTeam team, final Arena arena) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team, TeamLocationType.GIANT);

		final SkyGiant giant = SkyGiant.createGiant(arena, team);
		final Giant bukkit = (Giant) giant.getBukkitEntity();

		giant.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		team.onGiantSpawn(bukkit, arena);

		world.addEntity(giant, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public void spawnBeast(final Beast<?> beast, final Arena arena) {
		Valid.checkBoolean(beastEntities.containsKey(beast.getName()), "Attempt to spawn not registered beast " + beast.getName());

		final org.bukkit.World arenaWorld = arena.getWorld();
		final WorldServer world = ((CraftWorld) arenaWorld).getHandle();
		final Location loc = arena.getSettings().getArenaLocation(ArenaLocationType.BEAST);

		final Constructor<? extends EntityCreature> spawnBeast = beastEntities.get(beast.getName());
		final EntityCreature entity = ReflectionUtil.instantiate(spawnBeast, arena, world);
		final Creature bukkit = (Creature) entity.getBukkitEntity();

		entity.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		beast.prepareEntity(bukkit, arena);

		entity.getAttributeInstance(GenericAttributes.c).setValue(1);
		entity.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0);
		entity.setCustomName("");

		// In 1.8 setCustomNameVisible(true) doesn't work, so we just show the name with a hologram
		final ArmorStand customName = arenaWorld.spawn(loc.add(0, entity.length + 0.2, 0), ArmorStand.class);

		customName.setMarker(true);
		customName.setVisible(false);
		customName.setGravity(false);
		Remain.setCustomName(customName, Replacer.replaceArray(Messages.Ingame.Beast.DISPLAY_NAME, "name", beast.getName()));
		CompMetadata.setTempMetadata(bukkit, "CustomNameHologram", customName);

		world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);
	}

	@Override
	public void spawnCentaurCreeper(final Location location) {
		final WorldServer world = ((CraftWorld) location.getWorld()).getHandle();
		final CentaurCreeper creeper = CentaurCreeper.create(world, location);
		final Creeper bukkit = (Creeper) creeper.getBukkitEntity();

		creeper.setPowered(true);
		creeper.setLocation(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
		creeper.getAttributeInstance(GenericAttributes.maxHealth).setValue(30);
		creeper.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0.3);

		setMaxFuseTicks(bukkit, 15);
		CompMetadata.setTempMetadata(bukkit, Constants.Metadata.BEAST_EXPLOSIVE_TAG, true);

		world.addEntity(creeper, CreatureSpawnEvent.SpawnReason.CUSTOM);
	}

	@Override
	public void clearGoals(final Creature entity) {
		final PathfinderGoalSelector goalSelector = ((CraftCreature) entity).getHandle().goalSelector;
		final List<?> goals = ReflectionUtil.getFieldContent(goalSelector, "b");

		goals.clear();
	}

	@Override
	public void addLookGoal(final Creature entity) {
		final EntityInsentient handle = ((CraftCreature) entity).getHandle();

		handle.goalSelector.a(1, new LookAtPlayingPlayerGoal(handle));
	}

	@Override
	public void turnTowards(final Creature entity, final Entity lookAt) {
		final EntityInsentient handle = ((CraftCreature) entity).getHandle();
		final Location eyeLocation = entity.getEyeLocation();
		final Location lookLoc = lookAt instanceof LivingEntity ? ((LivingEntity) lookAt).getEyeLocation() : lookAt.getLocation();

		eyeLocation.setDirection(lookLoc.subtract(eyeLocation).toVector());
		final float yaw = eyeLocation.getYaw();

		handle.yaw = yaw;
		handle.aI = yaw;
		handle.aJ = yaw;
		handle.aK = yaw;
	}

	@Override
	public void swingGolemArms(final IronGolem golem) {
		final EntityIronGolem handle = ((CraftIronGolem) golem).getHandle();

		handle.world.broadcastEntityEffect(handle, (byte) 4);
	}

	private static final Method SET_GOAL_TARGET = ReflectionUtil.getDeclaredMethod(EntityGuardian.class, "b", int.class);

	@Override
	public void setLaser(final Guardian guardian, final boolean hasLaser) {
		final EntityGuardian handle = (EntityGuardian) ((CraftGuardian) guardian).getHandle();
		final LivingEntity target = guardian.getTarget();

		ReflectionUtil.invoke(SET_GOAL_TARGET, handle, !hasLaser || target == null ? 0 : target.getEntityId());
	}

	@Override
	public void setMaxFuseTicks(final Creeper creeper, final int fuseTicks) {
		final NBTEntity nbt = new NBTEntity(creeper);

		nbt.setInteger("Fuse", fuseTicks);
	}

	@Override
	public void setStanding(final Horse horse, final boolean standing) {
		((CraftHorse) horse).getHandle().s(standing);
	}

	@Override
	public ThrownPotion spawnThrownPotion(final org.bukkit.inventory.ItemStack potion, final Location location) {
		final WorldServer world = ((CraftWorld) location.getWorld()).getHandle();
		final EntityPotion entity = new EntityPotion(world, location.getX(), location.getY(), location.getZ(), CraftItemStack.asNMSCopy(potion));

		world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return (ThrownPotion) entity.getBukkitEntity();
	}

	@Override
	public void setFlying(final Player player, final boolean flying) {
		player.setFlying(flying);

		((CraftPlayer) player).getHandle().updateAbilities();
	}

	// -----------------------------------------------------------------------------------
	// Misc
	// -----------------------------------------------------------------------------------

	@Override
	public Color getPotionColor(final PotionEffectType effect) {
		return Color.fromRGB(((CraftPotionEffectType) effect).getHandle().k());
	}

	private final Map<String, SimpleSound> simpleSoundCache = new HashMap<>();
	private final Map<String, SimpleSound_1_8> compSoundCache = new HashMap<>();

	@Override
	public void playSound(final Player player, final Location location, final String sound) {
		SimpleSound converted = simpleSoundCache.get(sound);

		// Convert into SimpleSound to check for fallback sound
		if (converted == null) {
			converted = new SimpleSound(sound);

			simpleSoundCache.put(sound, converted);
		}

		// Fallback detected, play the 1.8 compatible sound
		if (isFallback(sound, converted.getSound())) {
			SimpleSound_1_8 compSound = compSoundCache.get(sound);

			if (compSound == null) {
				compSound = new SimpleSound_1_8(sound);

				compSoundCache.put(sound, compSound);
			}

			if (player != null)
				compSound.play(player);
			else
				compSound.play(location);

		}
		// Not a fallback sound, we can play the SimpleSound
		else {
			if (player != null)
				converted.play(player);
			else
				converted.play(location);
		}
	}

	private final Map<String, String> rawSoundCache = new HashMap<>();

	/*
	 * Checks if the parsed sound is the fallback provided by CompSound,
	 * by that we will know if CompSound can parse it or not
	 */
	private boolean isFallback(final String sound, final Sound parsed) {
		String rawSound = rawSoundCache.get(sound);

		if (rawSound == null) {
			final String[] values = sound.contains(", ") ? StringUtils.splitByWholeSeparator(sound, ", ") : StringUtils.split(sound, " ");

			rawSound = values[0];
			rawSoundCache.put(sound, rawSound);
		}

		return parsed == Sound.LEVEL_UP && !"ENTITY_PLAYER_LEVELUP".equals(rawSound);
	}
}
