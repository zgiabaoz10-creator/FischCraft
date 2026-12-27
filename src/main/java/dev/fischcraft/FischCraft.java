package dev.fischcraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.FishingRodItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class FischCraft implements ModInitializer {
    public static final String MOD_ID = "fischcraft";
    private static final Map<UUID, Integer> SELECTED = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_CAST = new ConcurrentHashMap<>();

    private static final String[] SKILLS = {
        "Slash", "Water Slash", "Lightning Strike", "Aqua Burst",
        "Whirlpool", "Spirit Hook", "Meteor Cast"
    };

    public static final Item FISCH_ROD = Registry.register(
        Registries.ITEM,
        Identifier.of(MOD_ID, "fisch_rod"),
        new FischRod(new Item.Settings().maxDamage(256))
    );

    @Override
    public void onInitialize() {
        System.out.println("[FischCraft] Loaded seven rod skills.");
    }

    private static class FischRod extends FishingRodItem {
        FischRod(Settings settings) { super(settings); }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);

            // Keep vanilla cast/reel behaviour whenever the player is not selecting/using a skill.
            if (user.fishHook == null) {
                if (user.isSneaking()) {
                    if (!world.isClient) {
                        UUID id = user.getUuid();
                        int selected = (SELECTED.getOrDefault(id, 0) + 1) % SKILLS.length;
                        SELECTED.put(id, selected);
                        user.sendMessage(Text.literal("§bFischCraft §7» §fSelected: §e" + SKILLS[selected]), true);
                    }
                    return TypedActionResult.success(stack, world.isClient);
                }
                return super.use(world, user, hand);
            }

            // Skills can only be activated while a fishing bobber is active.
            // Sneak + right-click casts the selected skill; normal right-click reels in normally.
            if (user.isSneaking()) {
                if (!world.isClient) {
                    UUID id = user.getUuid();
                    int selected = SELECTED.getOrDefault(id, 0);
                    long now = world.getTime();
                    long last = LAST_CAST.getOrDefault(id, -1000L);
                    if (now - last < 12) {
                        user.sendMessage(Text.literal("§cSkill is recharging!"), true);
                        return TypedActionResult.fail(stack);
                    }
                    LAST_CAST.put(id, now);
                    cast((ServerWorld) world, user, selected);
                }
                return TypedActionResult.success(stack, world.isClient);
            }

            return super.use(world, user, hand);
        }
    }

    private static void cast(ServerWorld world, PlayerEntity player, int skill) {
        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();
        var look = player.getRotationVec(1.0F);
        double tx = x + look.x * 4.0;
        double ty = y + look.y * 4.0;
        double tz = z + look.z * 4.0;

        world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP,
            SoundCategory.PLAYERS, 0.9F, 0.8F + skill * 0.08F);

        switch (skill) {
            case 0 -> {
                for (int i = -3; i <= 3; i++) {
                    world.spawnParticles(ParticleTypes.SWEEP_ATTACK, tx, ty + i * 0.18, tz, 1, 0, 0, 0, 0);
                    world.spawnParticles(ParticleTypes.CRIT, tx, ty + i * 0.18, tz, 2, 0.12, 0.12, 0.12, 0.02);
                }
            }
            case 1 -> {
                world.spawnParticles(ParticleTypes.SPLASH, tx, ty, tz, 35, 0.8, 0.5, 0.8, 0.12);
                world.spawnParticles(ParticleTypes.BUBBLE, tx, ty, tz, 18, 0.6, 0.5, 0.6, 0.08);
            }
            case 2 -> {
                world.spawnParticles(ParticleTypes.ELECTRIC_SPARK, tx, ty + 1, tz, 45, 0.5, 1.0, 0.5, 0.15);
                world.spawnParticles(ParticleTypes.FLASH, tx, ty + 1, tz, 1, 0, 0, 0, 0);
                world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER,
                    SoundCategory.PLAYERS, 0.55F, 1.3F);
            }
            case 3 -> {
                world.spawnParticles(ParticleTypes.BUBBLE, tx, ty, tz, 60, 1.2, 1.0, 1.2, 0.16);
                world.spawnParticles(ParticleTypes.SPLASH, tx, ty, tz, 45, 1.0, 0.8, 1.0, 0.2);
            }
            case 4 -> {
                for (int ring = 0; ring < 3; ring++) {
                    for (int i = 0; i < 20; i++) {
                        double a = i * Math.PI / 10.0;
                        double r = 0.45 + ring * 0.35;
                        world.spawnParticles(ParticleTypes.BUBBLE,
                            tx + Math.cos(a) * r, y + ring * 0.25, tz + Math.sin(a) * r,
                            1, 0, 0.04, 0, 0.01);
                    }
                }
                world.spawnParticles(ParticleTypes.SPLASH, tx, y, tz, 25, 0.7, 0.2, 0.7, 0.08);
            }
            case 5 -> {
                for (int i = 1; i <= 12; i++) {
                    double f = i / 12.0;
                    world.spawnParticles(ParticleTypes.END_ROD,
                        x + (tx - x) * f, y + (ty - y) * f, z + (tz - z) * f,
                        2, 0.04, 0.04, 0.04, 0.01);
                }
                world.spawnParticles(ParticleTypes.SOUL, tx, ty, tz, 20, 0.35, 0.35, 0.35, 0.05);
            }
            case 6 -> {
                world.spawnParticles(ParticleTypes.FLAME, tx, ty + 2, tz, 45, 0.5, 0.8, 0.5, 0.12);
                world.spawnParticles(ParticleTypes.LAVA, tx, ty, tz, 12, 0.45, 0.2, 0.45, 0.02);
                world.spawnParticles(ParticleTypes.EXPLOSION, tx, ty, tz, 1, 0, 0, 0, 0);
            }
        }
    }
}
