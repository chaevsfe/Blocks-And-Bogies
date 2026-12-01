package com.weido.create_bb.data.compat.steamnrails;

import com.weido.create_bb.mixin.snr.ScreenInvoker;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;

public class JankWidgetRenderer {
    public static <T extends GuiEventListener & Renderable & NarratableEntry> void addRenderableWidgetReflect(Screen screen, T widget) {
        ((ScreenInvoker) screen).create_bb$addRenderableWidget(widget);
    }
}
