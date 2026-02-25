package com.DBCExpansion.dbcexpansion.item;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class DimensionSwordItem extends ItemSword implements IAnimatable {
    private final AnimationFactory factory = new AnimationFactory(this);
    private static final String NBT_KEY = "IsActivated"; // 与控制器读取键名严格一致

    public static final Item.ToolMaterial DIMENSION_MATERIAL = EnumHelper.addToolMaterial(
        "DIMENSION",
        3,
        -1,
        8.0F,
        0.0F,
        10
    );

    public DimensionSwordItem() {
        super(DIMENSION_MATERIAL);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("dimension_sword");
        this.setTextureName("dbcexpansion:dimension_sword"); // 确保 textures/items/dimension_sword.png 存在
    }

    private void toggleState(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        tag.setBoolean(NBT_KEY, !tag.getBoolean(NBT_KEY));
    }

    private boolean isActivated(ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null && tag.getBoolean(NBT_KEY);
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "main_controller", 0, event -> {
            java.util.List<ItemStack> extraData = event.getExtraDataOfType(ItemStack.class);
            if (extraData == null || extraData.isEmpty()) {
                return PlayState.STOP;
            }
            ItemStack stack = extraData.get(0);
            boolean activated = isActivated(stack);
            event.getController().transitionLengthTicks = 10;
            event.getController().setAnimation(
                new AnimationBuilder().addAnimation(
                    activated ? "Activated" : "Normal",
                    true
                )
            );
            return PlayState.CONTINUE;
        }));
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            toggleState(stack);
        }
        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
        return stack;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.none;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 1;
    }


    @Override
    public float func_150931_i() {
        return 0.0F;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        boolean active = isActivated(stack);
        list.add("§7状态: " + (active ? "§a[激活]" : "§c[待机]"));
        list.add("§e右键切换维度形态");
    }
}
