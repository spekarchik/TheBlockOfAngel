package com.pekar.angelblock.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public class BlockConditions
{
    BlockConditions()
    {

    }

    public boolean isNearLava(Level level, BlockPos pos)
    {
        return isNearBlock(level, pos, Blocks.LAVA);
    }

    public boolean isNearWater(Level level, BlockPos pos)
    {
        return isNearBlock(level, pos, Blocks.WATER);
    }

    public boolean isNearBlock(Level level, BlockPos pos, Block blockToCheck)
    {
        final int posX = pos.getX(), posY = pos.getY(), posZ = pos.getZ();

        for (int x = posX - 1; x <= posX + 1; x++)
        {
            for (int y = posY; y <= posY + 1; y++)
            {
                if (x != posX && y != posY) continue;

                for (int z = posZ - 1; z <= posZ + 1; z++)
                {
                    if (z != posZ && (x != posX || y != posY)) continue;

                    var blockState = level.getBlockState(new BlockPos(x, y, z));
                    if (blockState.is(blockToCheck)) return true;
                }
            }
        }

        return false;
    }

    public boolean isNearBlockHorizontal(Level level, BlockPos pos, Block block)
    {
        return level.getBlockState(pos.east()).is(block) || level.getBlockState(pos.west()).is(block)
                || level.getBlockState(pos.north()).is(block) || level.getBlockState(pos.south()).is(block);
    }

    public boolean isNearBlockHorizontal(Level level, BlockPos pos, TagKey<Block> tag)
    {
        return level.getBlockState(pos.east()).is(tag) || level.getBlockState(pos.west()).is(tag)
                || level.getBlockState(pos.north()).is(tag) || level.getBlockState(pos.south()).is(tag);
    }

    public boolean isNearWaterHorizontal(Level level, BlockPos pos)
    {
        return level.isWaterAt(pos.east()) || level.isWaterAt(pos.west()) || level.isWaterAt(pos.north())
                || level.isWaterAt(pos.south());
    }

    public final boolean canSustainSugarCane(Level level, BlockPos pos)
    {
        if (!isNearWaterHorizontal(level, pos) && !isNearBlockHorizontal(level, pos, Blocks.FROSTED_ICE)) return false;

        var soilBlockState = level.getBlockState(pos);

        return soilBlockState.is(BlockTags.SUBSTRATE_OVERWORLD) || soilBlockState.is(BlockTags.SAND);
    }

    public final boolean canSustainBamboo(Level level, BlockPos pos)
    {
        var soilBlockState = level.getBlockState(pos);
        return soilBlockState.is(BlockTags.SUPPORTS_BAMBOO) && !soilBlockState.is(Blocks.BAMBOO) && !soilBlockState.is(Blocks.BAMBOO_SAPLING);
    }

    public final boolean canSustainPlant(Level level, BlockPos soilPos, BlockState plantBlockState)
    {
        var soilBlockState = level.getBlockState(soilPos);

        if (plantBlockState.is(BlockTags.CROPS))
        {
            return soilBlockState.is(Blocks.FARMLAND);
        }
        else if (plantBlockState.is(Blocks.NETHER_WART))
        {
            return soilBlockState.is(Blocks.SOUL_SAND);
        }
        else if (plantBlockState.is(Blocks.SWEET_BERRY_BUSH))
        {
            return soilBlockState.is(BlockTags.SUBSTRATE_OVERWORLD) || soilBlockState.is(Blocks.FARMLAND);
        }
        else if (plantBlockState.is(Blocks.SUGAR_CANE))
        {
            return canSustainSugarCane(level, soilPos);
        }
        else if (plantBlockState.is(Blocks.BAMBOO))
        {
            return canSustainBamboo(level, soilPos);
        }
        else if (plantBlockState.is(Blocks.CHORUS_FLOWER))
        {
            return soilBlockState.is(Blocks.END_STONE);
        }
        else
        {
            return true;
        }
    }

    public boolean isAboveWaterBlock(Level level, BlockPos pos)
    {
        var belowPos = pos.below();
        return level.isWaterAt(belowPos) && level.getFluidState(belowPos).getAmount() == FluidState.AMOUNT_FULL;
    }

    public boolean isUnderAirBlock(Level level, BlockPos pos)
    {
        return level.isEmptyBlock(pos.above());
    }
}
