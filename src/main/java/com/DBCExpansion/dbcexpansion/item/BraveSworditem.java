package com.DBCExpansion.dbcexpansion.item;

import JinRyuu.JRMCore.JRMCoreH;
import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.buff.DBCExpansioneffect;
import com.DBCExpansion.dbcexpansion.buff.Hopesword;
import com.DBCExpansion.dbcexpansion.config.Config;
import kamkeel.npcdbc.controllers.DBCEffectController;
import kamkeel.npcdbc.data.effects.AddonEffect;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.SoundKeyframeEvent;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class BraveSworditem extends ItemSword implements IAnimatable {
    public AnimationFactory factory = new AnimationFactory(this);
    private final String controllerName = "swordController";

    public static final Item.ToolMaterial BRAVE_MATERIAL = EnumHelper.addToolMaterial(
        "BRAVE",
        3,
        -1,
        0.0F,
        996.0F,
        30
    );

    private <P extends ItemSword & IAnimatable> PlayState predicate(AnimationEvent<P> event) {
        event.getController().setAnimation(new AnimationBuilder().addAnimation("idle", true));
        return PlayState.CONTINUE;
    }

    public BraveSworditem() {
        super(BRAVE_MATERIAL);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("brave_sword");
        this.setTextureName("dbcexpansion:brave_sword");
    }

    public static void checkAndRemoveEffect(EntityPlayer player) {
        ItemStack heldItem = player.getHeldItem();

        // 如果没拿着剑但有效果，就移除效果
        if (!(heldItem != null && heldItem.getItem() instanceof BraveSworditem) &&
            DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword)) {

            // 移除效果
            if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword)) {
                AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
                if (effect instanceof Hopesword) {
                    ((Hopesword) effect).forceEnd(player);
                }
                DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
            }

            // 关闭玩家背包中所有 BraveSworditem 的动画状态
            for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
                ItemStack stack = player.inventory.getStackInSlot(i);
                if (stack != null && stack.getItem() instanceof BraveSworditem) {
                    if (!stack.hasTagCompound()) {
                        stack.setTagCompound(new NBTTagCompound());
                    }
                    NBTTagCompound tag = stack.getTagCompound();
                    // 关闭动画状态
                    if (tag.getBoolean("kisword_active")) {
                        tag.setBoolean("kisword_active", false);
                    }
                }
            }
        }
    }
    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 0, event -> {
            ItemStack stack = (ItemStack) event.getExtraDataOfType(ItemStack.class).get(0);
            NBTTagCompound tag = stack.getTagCompound();
            boolean active = tag != null && tag.getBoolean("kisword_active");

            if (active) {
                // 播放循环动画
                event.getController().setAnimation(
                    new AnimationBuilder().loop("kisword")
                );
                return PlayState.CONTINUE;
            } else {
                // 停止动画
                event.getController().clearAnimationCache();
                return PlayState.STOP;
            }
        }));
    }


    private <ENTITY extends IAnimatable> void soundListener(SoundKeyframeEvent<ENTITY> event) {
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) {
            return stack;
        }

        // 确保有NBT数据
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }

        NBTTagCompound tag = stack.getTagCompound();
        boolean active = tag.getBoolean("kisword_active");

        if (active) {
            // 关闭效果 - 先强制结束效果，再移除
            if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword)) {
                // 获取效果实例并调用 forceEnd
                AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
                if (effect instanceof Hopesword) {
                    ((Hopesword) effect).forceEnd(player);
                }
            }
            DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
            tag.setBoolean("kisword_active", false);

        } else {
            // 检测玩家能量是否达到配置的阈值
            int playerEnergy = JRMCoreH.getInt(player, "jrmcEnrgy");
            int requiredEnergy = Config.HOPESWORD_ENERGY_REQUIRED;

            if (playerEnergy >= requiredEnergy) {
                DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.Hopesword);
                tag.setBoolean("kisword_active", true);
            } else {
                player.addChatMessage(new ChatComponentText(
                    StatCollector.translateToLocalFormatted("item.hopesword.insufficient_energy",
                        playerEnergy, requiredEnergy)
                ));
            }
        }

        return stack;
    }


    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }


    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.hopesword.desc1"));
        list.add(StatCollector.translateToLocal("item.hopesword.desc2"));
    }

    @Override
    public float func_150931_i() {
        return 1000.0F;
    }

    public float getDamageVsEntity() {
        return 1000.0F;
    }

    public net.minecraft.item.Item.ToolMaterial getToolMaterial() {
        return ToolMaterial.EMERALD;
    }
}
