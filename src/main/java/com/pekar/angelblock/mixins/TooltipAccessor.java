package com.pekar.angelblock.mixins;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(Tooltip.class)
public interface TooltipAccessor
{
    @Accessor("title")
    @Nullable Component angelblock$getTitle();

    @Accessor("messages")
    List<Component> angelblock$getMessages();

    @Accessor("extraSpaceAfterTitle")
    boolean angelblock$hasExtraSpaceAfterTitle();
}
