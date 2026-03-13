package com.northern.apemod.item;

import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ToolComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;

import java.util.List;

public class PrimalAxeItem extends Item {

    public PrimalAxeItem(Settings settings) {
        super(settings.maxDamage(500).component(DataComponentTypes.TOOL, createToolComponent()));
    }

    private static ToolComponent createToolComponent() {
        return new ToolComponent(
            List.of(
                ToolComponent.Rule.ofAlwaysDropping(BlockTags.LOGS, 100.0f),
                ToolComponent.Rule.ofAlwaysDropping(BlockTags.LEAVES, 100.0f)
            ),
            1.0f, // default mining speed
            1     // damage per block
        );
    }
}
