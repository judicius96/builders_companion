package com.builderscompanion.bcadditions.item;

import com.builderscompanion.bcadditions.config.BCAdditionsConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class TokenOfSolItem extends Item {

    /** Entity string tag so datapacks/commands can see it easily */
    public static final String SUNWARD_TAG = "bc_additions.sunward";

    /** PersistentData key (optional convenience for code checks) */
    public static final String SUNWARD_PDATA = "bc_additions_sunward";

    /** Require daylight + sky access */
    private final boolean requireSunlight;

    /** Consume item vs damage item */
    private final boolean consumeOnUse;

    public TokenOfSolItem(Properties props, boolean requireSunlight, boolean consumeOnUse) {
        super(props);
        this.requireSunlight = requireSunlight;
        this.consumeOnUse = consumeOnUse;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        tooltip.add(Component.translatable("tooltip.bc_additions.token_of_sol.title")
                .withStyle(ChatFormatting.GOLD));

        if (Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.bc_additions.token_of_sol.desc1")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.bc_additions.token_of_sol.desc2")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.bc_additions.hold_shift")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    @Override
    public InteractionResult interactLivingEntity(
            ItemStack stack,
            Player player,
            LivingEntity target,
            InteractionHand hand
    ) {
        // HARD CONFIG GATE
        if (!BCAdditionsConfig.COMMON.enableTokenOfSol.get()) {
            return InteractionResult.PASS;
        }

        Level level = player.level();
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        if (!(target instanceof Hoglin) && !(target instanceof Piglin)) {
            return InteractionResult.PASS;
        }

        // Optional sunlight gating
        if (requireSunlight) {
            if (!level.isDay()) return InteractionResult.PASS;
            if (!level.canSeeSky(target.blockPosition().above())) return InteractionResult.PASS;
            if (level.getMaxLocalRawBrightness(target.blockPosition().above()) < 8) return InteractionResult.PASS;
        }

        // Already applied?
        if (target.getTags().contains(SUNWARD_TAG)
                || target.getPersistentData().getBoolean(SUNWARD_PDATA)) {
            return InteractionResult.PASS;
        }

        // Apply zombification immunity
        CompoundTag tag = new CompoundTag();
        target.saveWithoutId(tag);
        tag.putBoolean("IsImmuneToZombification", true);
        target.load(tag);

        // Mark entity
        target.addTag(SUNWARD_TAG);
        target.getPersistentData().putBoolean(SUNWARD_PDATA, true);

        // Feedback: sound + message (includes target name)
        if (level instanceof ServerLevel sl) {
            sl.playSound(
                    null,
                    target.blockPosition(),
                    SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS,
                    0.8f,
                    1.2f
            );

            player.displayClientMessage(
                    Component.translatable(
                                    "message.bc_additions.token_of_sol_applied",
                                    target.getDisplayName()
                            )
                            .withStyle(ChatFormatting.GOLD),
                    true
            );
        }

        // Consume or damage item
        if (!player.getAbilities().instabuild) {
            if (consumeOnUse) {
                stack.shrink(1);
            } else {
                stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
            }
        }

        return InteractionResult.CONSUME;
    }
}
