package com.radioactivegorilla.mixin;

import com.radioactivegorilla.MerchantContext;
import com.radioactivegorilla.config.VillagerTradeStatsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.inventory.MerchantMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MerchantScreen.class)
public abstract class VillagerTradeStatsMixin extends Screen {

    @Unique private static final int VILLAGER_XP_OFFSET_Y = -100;

    protected VillagerTradeStatsMixin(Component title) {
        super(title);
    }

    @Inject(method = "extractContents", at = @At("RETURN"))
    private void renderOverlay(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if(!isSupportedMerchant()) {
            return;
        }

        boolean villager = isVillager();

        VillagerTradeStatsConfig cfg = config();

        MerchantScreen merchantScreen = (MerchantScreen) (Object) this;
        MerchantMenu handler = merchantScreen.getMenu();
        Font font = Minecraft.getInstance().font;

        if (villager) {
            drawVillagerXp(graphics, font, handler, cfg);
        }
    }

    @Unique
    private void drawVillagerXp(GuiGraphicsExtractor context, Font font, MerchantMenu handler, VillagerTradeStatsConfig cfg) {
        if(cfg.showVillagerXp) {
            String villagerXpText = "Villager XP: " + handler.getTraderXp();
            int villagerXpTextY = this.height/2 + VILLAGER_XP_OFFSET_Y; //half of screen and 100 pixels up
            int villagerXpTextX = (this.width - font.width(villagerXpText))/2;

            context.text(font, villagerXpText, villagerXpTextX, villagerXpTextY, 0xFFFFFFFF, true);
        }
    }

    @Unique
    private boolean isVillager() {
        Entity entity = MerchantContext.get();
        return entity instanceof Villager;
    }

    @Unique
    private boolean isSupportedMerchant() {
        Entity entity = MerchantContext.get();
        return entity instanceof AbstractVillager;
    }

    @Unique
    private VillagerTradeStatsConfig config() {
        return VillagerTradeStatsConfig.get();
    }
}