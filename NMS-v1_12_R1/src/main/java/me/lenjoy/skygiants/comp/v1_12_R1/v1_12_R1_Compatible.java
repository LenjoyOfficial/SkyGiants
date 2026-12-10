package me.lenjoy.skygiants.comp.v1_12_R1;

import java.lang.reflect.Constructor;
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
import me.lenjoy.skygiants.comp.v1_12_R1.beast.CentaurCreeper;
import me.lenjoy.skygiants.model.ArenaLocationType;
import me.lenjoy.skygiants.model.SGTeam;
import me.lenjoy.skygiants.model.TeamLocationType;
import me.lenjoy.skygiants.model.arena.Arena;
import me.lenjoy.skygiants.model.arena.ArenaTeam;
import me.lenjoy.skygiants.util.ArenaUtil;
import me.lenjoy.skygiants.util.Constants;
import net.minecraft.server.v1_12_R1.EntityCreature;
import net.minecraft.server.v1_12_R1.EntityGuardian;
import net.minecraft.server.v1_12_R1.EntityInsentient;
import net.minecraft.server.v1_12_R1.EntityIronGolem;
import net.minecraft.server.v1_12_R1.EntityPotion;
import net.minecraft.server.v1_12_R1.EntityTypes;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import net.minecraft.server.v1_12_R1.IScoreboardCriteria;
import net.minecraft.server.v1_12_R1.ItemStack;
import net.minecraft.server.v1_12_R1.MinecraftKey;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityEquipment;
import net.minecraft.server.v1_12_R1.PacketPlayOutScoreboardObjective;
import net.minecraft.server.v1_12_R1.PacketPlayOutWorldBorder;
import net.minecraft.server.v1_12_R1.PathfinderGoalSelector;
import net.minecraft.server.v1_12_R1.World;
import net.minecraft.server.v1_12_R1.WorldBorder;
import net.minecraft.server.v1_12_R1.WorldServer;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftGuardian;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftHorse;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftIronGolem;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.craftbukkit.v1_12_R1.util.CraftMagicNumbers;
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
import org.mineacademy.fo.model.SimpleSound;
import org.mineacademy.fo.remain.CompMetadata;

import lombok.NonNull;
import lombok.SneakyThrows;

public final class v1_12_R1_Compatible extends Compatibility {

	private v1_12_R1_Compatible() {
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
		for (final SGTeam team : arena.getSettings().getTeams()) {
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

			final ArenaTeam ingameTeam = arena.getTeamStatistics(team);

			for (final Player player : ingameTeam.getPlayers()) {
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

			packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(equipment.getHelmet())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.CHEST, CraftItemStack.asNMSCopy(equipment.getChestplate())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.LEGS, CraftItemStack.asNMSCopy(equipment.getLeggings())));
			packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.FEET, CraftItemStack.asNMSCopy(equipment.getBoots())));

			hideArmorPackets.remove(updated.getUniqueId());

			for (final PacketPlayOutEntityEquipment packet : packets)
				((CraftPlayer) player).getHandle().playerConnection.sendPacket(packet);

		} else {
			Collection<PacketPlayOutEntityEquipment> packets = hideArmorPackets.get(updated.getUniqueId());

			// Create and cache a new packet for the player
			if (packets == null) {
				final ItemStack emptyItem = new ItemStack(CraftMagicNumbers.getItem(Material.AIR));

				packets = new HashSet<>();
				packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.HEAD, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.CHEST, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.LEGS, emptyItem));
				packets.add(new PacketPlayOutEntityEquipment(updatedId, EnumItemSlot.FEET, emptyItem));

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

	private final Map<String, Constructor<? extends EntityCreature>> beastEntities = new HashMap<>();

	@Override
	public void registerCustomEntities() {
		registerEntity(ShopVillager.class, "ShopVillager", 120);
		registerEntity(SkyGiant.class, "SkyGiant", 53);
		registerEntity(CentaurCreeper.class, "CentaurCreeper", 50);
	}

	@Override
	@SneakyThrows
	public void registerBeastEntity(final Beast<?> beast, @NonNull final Class<?> entityClass) {
		final String name = beast.getName();

		Valid.checkBoolean(EntityCreature.class.isAssignableFrom(entityClass), "Attempt to register non-NMS entity class " + entityClass + " for beast " + name);

		final Class<? extends EntityCreature> asCreature = entityClass.asSubclass(EntityCreature.class);
		final Constructor<? extends EntityCreature> constructor = asCreature.getDeclaredConstructor(Arena.class, World.class);

		Valid.checkBoolean(Modifier.isPrivate(constructor.getModifiers()), "Constructor of entity class " + entityClass + " must be private!");

		// Register the beast into NMS
		registerEntity(asCreature, beast.getName(), beast.getType().getTypeId());

		constructor.setAccessible(true);
		beastEntities.put(name, constructor);
	}

	/*
	 * Registers the entity class into NMS
	 */
	private void registerEntity(final Class<? extends net.minecraft.server.v1_12_R1.Entity> nmsClass, final String name, final int id) {
		EntityTypes.b.a(id, new MinecraftKey(name), nmsClass);
	}

	@Override
	public LivingEntity spawnShopVillager(final ArenaTeam team, final Arena arena) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team.getTeam(), TeamLocationType.SHOP);

		final ShopVillager villager = ShopVillager.spawnShop(arena, team);
		final Villager bukkit = (Villager) villager.getBukkitEntity();

		villager.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		team.onShopSpawn(bukkit, arena);

		world.addEntity(villager, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public Giant spawnGiant(final ArenaTeam team, final Arena arena) {
		final WorldServer world = ((CraftWorld) arena.getWorld()).getHandle();
		final Location loc = arena.getSettings().getTeamLocation(team.getTeam(), TeamLocationType.GIANT);

		final SkyGiant giant = SkyGiant.createGiant(arena, team);
		final Giant bukkit = (Giant) giant.getBukkitEntity();

		giant.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		team.onGiantSpawn(bukkit, arena);

		world.addEntity(giant, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
	}

	@Override
	public Creature spawnBeast(final Beast<?> beast, final Arena arena) {
		Valid.checkBoolean(beastEntities.containsKey(beast.getName()), "Attempt to spawn not registered beast " + beast.getName());

		final org.bukkit.World arenaWorld = arena.getWorld();
		final WorldServer world = ((CraftWorld) arenaWorld).getHandle();
		final Location loc = arena.getSettings().getArenaLocation(ArenaLocationType.BEAST);

		final Constructor<? extends EntityCreature> spawnBeast = beastEntities.get(beast.getName());
		final EntityCreature entity = ReflectionUtil.instantiate(spawnBeast, arena, world);
		final Creature bukkit = (Creature) entity.getBukkitEntity();

		entity.setLocation(loc.getX(), loc.getY(), loc.getZ(), loc.getYaw(), loc.getPitch());
		bukkit.setCollidable(false);
		beast.prepareEntity(bukkit, arena);

		entity.getAttributeInstance(GenericAttributes.c).setValue(1);
		entity.getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(0);

		world.addEntity(entity, CreatureSpawnEvent.SpawnReason.CUSTOM);

		return bukkit;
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
		bukkit.setCollidable(false);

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
		handle.aN = yaw;
		handle.aO = yaw;
		handle.aP = yaw;
	}

	@Override
	public void swingGolemArms(final IronGolem golem) {
		final EntityIronGolem handle = ((CraftIronGolem) golem).getHandle();

		handle.world.broadcastEntityEffect(handle, (byte) 4);
	}

	private static final Method SET_GOAL_TARGET = ReflectionUtil.getDeclaredMethod(EntityGuardian.class, "a", int.class);

	@Override
	public void setLaser(final Guardian guardian, final boolean hasLaser) {
		final EntityGuardian handle = (EntityGuardian) ((CraftGuardian) guardian).getHandle();
		final LivingEntity target = guardian.getTarget();

		ReflectionUtil.invoke(SET_GOAL_TARGET, handle, !hasLaser || target == null ? 0 : target.getEntityId());
	}

	@Override
	public void setMaxFuseTicks(final Creeper creeper, final int fuseTicks) {
		creeper.setMaxFuseTicks(fuseTicks);
	}

	@Override
	public void setStanding(final Horse horse, final boolean standing) {
		((CraftHorse) horse).getHandle().setStanding(standing);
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
