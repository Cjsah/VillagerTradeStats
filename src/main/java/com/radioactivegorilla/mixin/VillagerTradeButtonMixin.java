package com.radioactivegorilla.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.radioactivegorilla.MerchantContext;
import com.radioactivegorilla.config.VillagerTradeStatsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(targets = "net.minecraft.client.gui.screens.inventory.MerchantScreen$TradeOfferButton")
public abstract class VillagerTradeButtonMixin extends Button.Plain {
    protected VillagerTradeButtonMixin(int x, int y, int width, int height, Component message, OnPress onPress, CreateNarration createNarration) {
        super(x, y, width, height, message, onPress, createNarration);
    }

    @Shadow
    @Final
    private MerchantOffer offer;

    @Unique private final VillagerTradeStatsConfig config = VillagerTradeStatsConfig.get();

    @Unique private final boolean isVillager = MerchantContext.get() instanceof Villager;

    @Unique private static final int MAX_COLOR = 0xFF55FF55;

    @Unique private static final int NORMAL_COLOR = 0xFFAAFFAA;

    @Inject(method = "extractButtonArrows", at = @At("HEAD"))
    private void renderUsesLeft(GuiGraphicsExtractor graphics, int decorHeight, CallbackInfo ci) {
        if (this.config.showUses) {
            int usesLeft = Math.max(0, this.offer.getMaxUses() - this.offer.getUses());
            graphics.text(
                Minecraft.getInstance().font,
                String.valueOf(usesLeft),
                this.getX() + 54,
                decorHeight + 10,
                0xFFFFFFFF,
                false
            );
        }
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void renderTradeXp(GuiGraphicsExtractor graphics, CallbackInfo ci, @Local(ordinal = 0) int decorHeight) {
        if (this.isVillager && this.config.showTradeXp) {
            int maxXp = this.getMaxXp();
            int xp = this.offer.getXp();
            boolean isMax = maxXp > 0 && xp == maxXp;

            graphics.text(
                Minecraft.getInstance().font,
                String.valueOf(xp),
                this.getX() + 45,
                decorHeight + 4,
                isMax ? MAX_COLOR : NORMAL_COLOR,
                isMax
            );
        }
    }

    @Unique
    private int getMaxXp() {
        int maxXp = 0;
        Screen screen = Minecraft.getInstance().gui.screen();
        if (screen instanceof MerchantScreen merchant) {
            MerchantOffers offers = merchant.getMenu().getOffers();
            for (MerchantOffer offer : offers) {
                maxXp = Math.max(maxXp, offer.getXp());
            }
        }
        return maxXp;
    }

}