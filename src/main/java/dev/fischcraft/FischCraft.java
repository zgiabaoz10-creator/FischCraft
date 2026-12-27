package dev.fischcraft;

import net.fabricmc.api.ModInitializer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.minecraft.item.Item.TooltipContext;

import java.util.List;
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

    // Rod stats are kept in one place so each rod can be balanced independently.
    public record RodStats(double lureSpeed, double luck, double stability, double lineLength) {}

    public static final RodStats BASIC_STATS = new RodStats(1.00, 1.00, 1.00, 1.00);
    public static final RodStats SWIFT_STATS = new RodStats(1.35, 0.90, 0.95, 1.10);
    public static final RodStats LUCKY_STATS = new RodStats(0.90, 1.45, 1.00, 1.00);
    public static final RodStats STEADY_STATS = new RodStats(0.95, 1.05, 1.50, 1.00);
    public static final RodStats LONGCAST_STATS = new RodStats(0.95, 1.00, 0.95, 1.60);

    public static final Item FISCH_ROD = registerRod("fisch_rod", BASIC_STATS, 256);
    public static final Item SWIFT_ROD = registerRod("swift_rod", SWIFT_STATS, 300);
    public static final Item LUCKY_ROD = registerRod("lucky_rod", LUCKY_STATS, 280);
    public static final Item STEADY_ROD = registerRod("steady_rod", STEADY_STATS, 340);
    public static final Item LONGCAST_ROD = registerRod("longcast_rod", LONGCAST_STATS, 320);

    private static Item registerRod(String name, RodStats stats, int durability) {
        return Registry.register(Registries.ITEM, Identifier.of(MOD_ID, name),
            new FischRod(new Item.Settings().maxDamage(durability), stats));
    }

    public static RodStats getStats(ItemStack stack) {
        Item item = stack.getItem();
        if (item == SWIFT_ROD) return SWIFT_STATS;
        if (item == LUCKY_ROD) return LUCKY_STATS;
        if (item == STEADY_ROD) return STEADY_STATS;
        if (item == LONGCAST_ROD) return LONGCAST_STATS;
        return BASIC_STATS;
    }

    @Override
    public void onInitialize() {
        System.out.println("[FischCraft] Loaded rod collection and seven rod skills.");
    }

    private static class FischRod extends FishingRodItem {
        private final RodStats stats;

        FischRod(Settings settings, RodStats stats) {
            super(settings);
            this.stats = stats;
        }

        @Override
        public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
            super.appendTooltip(stack, context, tooltip, type);
            tooltip.add(Text.literal("Lure Speed: " + format(stats.lureSpeed())).formatted(Formatting.AQUA));
            tooltip.add(Text.literal("Luck: " + format(stats.luck())).formatted(Formatting.GREEN));
            tooltip.add(Text.literal("Stability: " + format(stats.stability())).formatted(Formatting.YELLOW));
            tooltip.add(Text.literal("Line Length: " + format(stats.lineLength()) + "x").formatted(Formatting.LIGHT_PURPLE));
        }

        private static String format(double value) {
            return String.format(java.util.Locale.ROOT, "%.2f", value);
        }

        @Override
        public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
            ItemStack stack = user.getStackInHand(hand);

            // Preserve vanilla fishing whenever the player is not selecting or using a skill.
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

            // Sneak + right-click uses the selected skill; ordinary right-click reels in.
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
                        double radius = 0.45 + ring * 0.35;
                        world.spawnParticles(ParticleTypes.BUBBLE,
                            tx + Math.cos(a) * radius, y + ring * 0.25, tz + Math.sin(a) * radius,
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
