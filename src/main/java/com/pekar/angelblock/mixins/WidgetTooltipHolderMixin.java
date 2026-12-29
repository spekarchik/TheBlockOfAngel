package com.pekar.angelblock.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pekar.angelblock.Main;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;
import java.util.Optional;

// In 26.4 widget tooltips (container slots, item displays) are pre-split at a fixed
// 170px width in Tooltip.toCharSequence, which bypasses NeoForge's screen-width based
// wrapping used in 26.3. For mod items, route the tooltip through the List<Component>
// overload of setTooltipForNextFrame, which goes through ClientHooks.gatherTooltipComponents
// - the same code path 26.3 used - so lines wrap based on screen width instead of 170px.
@Mixin(WidgetTooltipHolder.class)
public abstract class WidgetTooltipHolderMixin
{
    @WrapOperation(method = "refreshTooltipForNextRenderPass", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZLnet/minecraft/resources/Identifier;I)V"))
    private void angelblock$restoreOldTooltipWrapping(GuiGraphicsExtractor graphics, Font font,
            List<FormattedCharSequence> lines, Optional<TooltipComponent> component, ItemStack stack,
            ClientTooltipPositioner positioner, int mouseX, int mouseY, boolean isFocused,
            Identifier style, int linesBeforeExtraSpace, Operation<Void> original)
    {
        if (angelblock$isModItem(stack))
        {
            Minecraft minecraft = Minecraft.getInstance();
            graphics.setTooltipForNextFrame(font, Screen.getTooltipFromItem(minecraft, stack), component, stack,
                    mouseX, mouseY, style, linesBeforeExtraSpace);
        }
        else
        {
            original.call(graphics, font, lines, component, stack, positioner, mouseX, mouseY, isFocused, style,
                    linesBeforeExtraSpace);
        }
    }

    private static boolean angelblock$isModItem(ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return false;
        }
        Identifier key = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return key != null && Main.MODID.equals(key.getNamespace());
    }
}