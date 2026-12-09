package com.pekar.angelblock.client.events;

import com.pekar.angelblock.Main;
import com.pekar.angelblock.client.keybinds.KeyRegistry;
import com.pekar.angelblock.potions.BlockBreakerPotion;
import com.pekar.angelblock.potions.PotionRegistry;
import com.pekar.angelblock.utils.Resources;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@EventBusSubscriber(modid = Main.MODID, value = Dist.CLIENT)
public final class ClientSetupEvents
{
    private ClientSetupEvents()
    {}

    public static void initStatic()
    {
        // do nothing
    }

    @SubscribeEvent
    public static void onRegisterKeyMappingsEvent(RegisterKeyMappingsEvent event)
    {
        event.register(KeyRegistry.NIGHT_VISION);
        event.register(KeyRegistry.JUMP_BOOST);
        event.register(KeyRegistry.SUPER_JUMP);
        event.register(KeyRegistry.GLOWING);
        event.register(KeyRegistry.REGENERATION);
        event.register(KeyRegistry.SLOW_FALLING);
        event.register(KeyRegistry.TOOL_MODE);
    }

    @SubscribeEvent
    public static void onRegisterRenderers(RegisterEvent event)
    {
        EntityRendererProvider<BlockBreakerPotion> rendererProvider = ThrownItemRenderer::new;
        event.register(ClientRegistries.ENTITY_RENDERER, renderers -> renderers.register(
                Resources.createResourceLocation(Main.MODID, "block_breaker_potion"), rendererProvider));
    }
}
