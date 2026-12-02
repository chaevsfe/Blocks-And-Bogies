package com.weido.create_bb.mixin.snr;

import com.railwayteam.railways.api.bogeymenu.v0.entry.BogeyEntry;
import com.railwayteam.railways.content.bogey_menu.BogeyMenuScreen;
import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerClient;
import com.simibubi.create.content.trains.bogey.BogeySizes;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.weido.create_bb.data.compat.steamnrails.JankWidgetRenderer;
import com.weido.create_bb.data.compat.steamnrails.MenuSwitchButton;
import com.weido.create_bb.data.menu.BogieStyleSelectionScreen;
import com.weido.create_bb.data.packets.BogieStylePacket;
import com.weido.create_bb.registry.BogiePackets;
import net.createmod.catnip.gui.ScreenOpener;
import net.createmod.catnip.gui.widget.AbstractSimiWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import com.weido.create_bb.mixin.AbstractSimiScreenAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BogeyMenuScreen.class)
public abstract class BogeyMenuScreenMixin {
    @Unique
    private BlockPos create_bb$targetPos;

    @Inject(method = "init", at = @At("TAIL"))
    private void create_bb$injectSwitchButton(CallbackInfo ci) {
        BogeyMenuScreen self = (BogeyMenuScreen) (Object) this;
        AbstractSimiScreenAccessor abstractSimiScreenAccessor = (AbstractSimiScreenAccessor) self;

        int x = abstractSimiScreenAccessor.getGuiLeft();
        int y = abstractSimiScreenAccessor.getGuiTop();
        BlockPos handoff = MenuSwitchButton.getTargetPos();
        if (handoff != null) {
            create_bb$targetPos = handoff;
            MenuSwitchButton.clearTargetPos();
        }

        var background = ((BogeyMenuScreenAccessor) this).getBackground();
        if (background != null) {
            BlockPos targetPos = create_bb$targetPos;
            IconButton switchButton = new IconButton(
                    x + background.width - 62,
                    y + background.height - 24,
                    AllIcons.I_DICE
            );
            switchButton.withCallback(() -> ScreenOpener.open(new BogieStyleSelectionScreen(targetPos)));
            switchButton.setToolTip(Component.translatable("create_bb.tooltips.switch_to_bb_menu").withStyle(s -> s.withColor(AbstractSimiWidget.HEADER_RGB.getRGB())));

            JankWidgetRenderer.addRenderableWidgetReflect(self, switchButton);
        }
    }

    @Inject(method = "onMenuClose", at = @At("TAIL"), remap = false)
    private void create_bb$onMenuClose(CallbackInfo ci) {
        BlockPos targetPos = create_bb$targetPos;
        create_bb$targetPos = null;
        if (targetPos == null)
            return;

        BogeyEntry selectedBogey = ((BogeyMenuScreenAccessor) this).getSelectedBogey();
        if (selectedBogey == null)
            return;

        BogeyStyle style = selectedBogey.bogeyStyle();
        BogeySizes.BogeySize size = BogeyMenuHandlerClient.getSize(style);
        BogiePackets.getChannel().sendToServer(new BogieStylePacket(style, size, targetPos));
    }
}
