package com.pekar.angelblock.network.packets;

import com.pekar.angelblock.clientaccess.ClientAccessor;
import com.pekar.angelblock.network.base.Packet;
import com.pekar.angelblock.network.base.ServerToClientPacket;
import com.pekar.angelblock.utils.SoundType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public class PlaySoundPacket extends ServerToClientPacket
{
    private final SoundEvent soundEvent;
    private final float pitch;

    public PlaySoundPacket()
    {
        this(null, 1.0F);
    }

    public PlaySoundPacket(SoundEvent soundEvent)
    {
        this(soundEvent, 1.0F);
    }

    public PlaySoundPacket(SoundEvent soundEvent, float pitch)
    {
        this.soundEvent = soundEvent;
        this.pitch = pitch;
    }

    @Override
    public String getPacketId()
    {
        return Packets.PlaySoundPacketId;
    }

    @Override
    public Packet decode(FriendlyByteBuf buffer)
    {
        var soundEvent = SoundEvent.createVariableRangeEvent(buffer.readIdentifier());
        var pitch = buffer.readFloat();
        return new PlaySoundPacket(soundEvent, pitch);
    }

    @Override
    public void encode(FriendlyByteBuf buffer)
    {
        buffer.writeIdentifier(soundEvent != null ? soundEvent.location() : SoundEvents.BONE_MEAL_USE.location());
        buffer.writeFloat(pitch);
    }

    @Override
    public void onReceive(Player player)
    {
        ClientAccessor.networkAccessor().playClientSound(soundEvent, 1.0F, pitch);
    }

    private SoundEvent getSound(SoundType soundType)
    {
        return switch (soundType)
        {
            case PLANT -> SoundEvents.CROP_PLANTED.value();
            case BLOCK_CHANGED -> SoundEvents.STONE.breakSound().orElseThrow().value();
            case WATER_PLACED -> SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
            case LAVA_PLACED -> SoundEvents.LAVA_POP;
            case STEAM -> SoundEvents.LAVA_EXTINGUISH;
            case AMETHYST_FOUND -> SoundEvents.NOTE_BLOCK_XYLOPHONE.value();
            case DIAMOND_FOUND -> SoundEvents.NOTE_BLOCK_IRON_XYLOPHONE.value();
            case ORE_FOUND -> SoundEvents.GRAVEL.placeSound().orElseThrow().value();
            case SCULK_FOUND -> SoundEvents.SCULK_CLICKING;
            case INFESTED_BLOCK -> SoundEvents.SILVERFISH_DEATH;
            case BONEMEAL -> SoundEvents.BONE_MEAL_USE;
            case RAIL_PLACED -> SoundEvents.METAL.placeSound().orElseThrow().value();
            case REDSTONE_WIRE_PLACED, STONE_PLACED -> SoundEvents.STONE.placeSound().orElseThrow().value();
            case WOOD_PLACED -> SoundEvents.WOOD.placeSound().orElseThrow().value();
            case RAILS_FOUND -> SoundEvents.ANVIL_LAND;
            case MINECRAFT -> soundEvent;
            case UNDEFINED -> null;
        };
    }
}
