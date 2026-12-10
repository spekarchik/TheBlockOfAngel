package com.pekar.angelblock.mixins;

import com.pekar.angelblock.Main;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ClientHooks;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(WidgetTooltipHolder.class)
public abstract class WidgetTooltipHolderMixin
{
    @Shadow
    private @Nullable Tooltip tooltip;

    @Shadow
    protected abstract ClientTooltipPositioner createTooltipPositioner(
            ScreenRectangle screenRectangle,
            boolean isHovered,
            boolean isFocused,
            boolean besideCursor
    );

    // MC 26.4 routes item slot/widget tooltips through Tooltip.toCharSequence, which hard-wraps at 170px.
    // Restore MC 26.3 screen-width-based wrapping via ClientHooks.gatherTooltipComponents for AngelBlock items only.
    @Inject(
            method = "refreshTooltipForNextRenderPass",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/Tooltip;toCharSequence(Lnet/minecraft/client/Minecraft;)Ljava/util/List;"
            ),
            cancellable = true
    )
    private void angelblock$useScreenWidthTooltipWrapping(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            boolean isHovered,
            boolean isFocused,
            ScreenRectangle screenRectangle,
            CallbackInfo ci
    )
    {
        if (this.tooltip == null)
        {
            return;
        }

        ItemStack item = this.tooltip.getTooltipItem();
        if (!angelblock$isModItem(item))
        {
            return;
        }

        TooltipAccessor tooltipAccessor = (TooltipAccessor) this.tooltip;
        Component title = tooltipAccessor.angelblock$getTitle();
        List<Component> messages = tooltipAccessor.angelblock$getMessages();
        List<Component> lines = new ArrayList<>((title != null ? 1 : 0) + messages.size());
        if (title != null)
        {
            lines.add(title);
        }
        lines.addAll(messages);

        Minecraft minecraft = Minecraft.getInstance();
        int anchorX = !isHovered && isFocused && minecraft.getLastInputType().isKeyboard()
                ? screenRectangle.left()
                : mouseX;
        List<ClientTooltipComponent> components = ClientHooks.gatherTooltipComponents(
                item,
                lines,
                this.tooltip.component(),
                anchorX,
                graphics.guiWidth(),
                graphics.guiHeight(),
                minecraft.font
        );

        ClientTooltipPositioner positioner = this.createTooltipPositioner(
                screenRectangle,
                isHovered,
                isFocused,
                this.tooltip.besideCursor()
        );
        int linesBeforeExtraSpace = tooltipAccessor.angelblock$hasExtraSpaceAfterTitle() ? 1 : 0;

        GuiGraphicsExtractorAccessor graphicsAccessor = (GuiGraphicsExtractorAccessor) graphics;
        graphicsAccessor.angelblock$setTooltipStack(item);
        try
        {
            graphicsAccessor.angelblock$setTooltipForNextFrameInternal(
                    minecraft.font,
                    components,
                    mouseX,
                    mouseY,
                    positioner,
                    this.tooltip.style(),
                    isFocused,
                    linesBeforeExtraSpace
            );
        }
        finally
        {
            graphicsAccessor.angelblock$setTooltipStack(ItemStack.EMPTY);
        }

        ci.cancel();
    }

    @Unique
    private static boolean angelblock$isModItem(ItemStack stack)
    {
        return !stack.isEmpty()
                && Main.MODID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace());
    }
}
