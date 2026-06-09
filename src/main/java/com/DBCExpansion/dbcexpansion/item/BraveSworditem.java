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

    public static final Item.ToolMaterial BRAVE_MATERIAL = EnumHelper.addToolMaterial(
        "BRAVE",
        3,
        -1,
        0.0F,
        996.0F,
        30
    );

    public BraveSworditem() {
        super(BRAVE_MATERIAL);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("brave_sword");
        this.setTextureName("dbcexpansion:brave_sword");
    }

    @Override
    public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean isSelected) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer player)) return;

        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        boolean swordActive = tag.getBoolean("kisword_active");

        boolean hasEffect = DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword);

        if (isSelected) {
            // 手持时同步效果
            if (swordActive != hasEffect) {
                if (swordActive) {
                    DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.Hopesword);
                } else if (hasEffect) {
                    AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
                    if (effect instanceof Hopesword) ((Hopesword) effect).forceEnd(player);
                    DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
                }
            }
        } else {
            // 非手持但 NBT 还是激活状态 → 强制关闭（解决动画不关闭）
            if (swordActive && hasEffect) {
                AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
                if (effect instanceof Hopesword) ((Hopesword) effect).forceEnd(player);
                DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
                tag.setBoolean("kisword_active", false);
            }
        }
    }

    public static void checkAndRemoveEffect(EntityPlayer player) {
        ItemStack heldItem = player.getHeldItem();
        boolean holdingActive = (heldItem != null
                && heldItem.getItem() instanceof BraveSworditem
                && heldItem.hasTagCompound()
                && heldItem.getTagCompound().getBoolean("kisword_active"));

        if (!holdingActive && DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword)) {
            AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
            if (effect instanceof Hopesword) ((Hopesword) effect).forceEnd(player);
            DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
        }
    }

    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 0, event -> {
            ItemStack stack = null;
            if (event.getExtraDataOfType(ItemStack.class) != null && !event.getExtraDataOfType(ItemStack.class).isEmpty()) {
                stack = event.getExtraDataOfType(ItemStack.class).get(0);
            }
            if (stack == null || !stack.hasTagCompound()) {
                return PlayState.STOP;
            }
            NBTTagCompound tag = stack.getTagCompound();

            if (tag.getBoolean("displayForced")) {
                event.getController().setAnimation(new AnimationBuilder().loop("idle"));
                return PlayState.CONTINUE;
            }

            boolean active = tag.getBoolean("kisword_active");
            if (active) {
                event.getController().setAnimation(new AnimationBuilder().loop("kisword"));
                return PlayState.CONTINUE;
            } else {
                event.getController().clearAnimationCache();
                return PlayState.STOP;
            }
        }));
    }

    private <ENTITY extends IAnimatable> void soundListener(SoundKeyframeEvent<ENTITY> event) {}

    @Override public AnimationFactory getFactory() { return this.factory; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        NBTTagCompound tag = stack.getTagCompound();
        boolean active = tag.getBoolean("kisword_active");

        if (active) {
            if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Hopesword)) {
                AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.Hopesword);
                if (effect instanceof Hopesword) ((Hopesword) effect).forceEnd(player);
            }
            DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Hopesword);
            tag.setBoolean("kisword_active", false);
        } else {
            int playerEnergy = JRMCoreH.getInt(player, "jrmcEnrgy");
            float requiredEnergy = Config.gravityCalculationRatio;
            if (playerEnergy >= requiredEnergy) {
                DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.Hopesword);
                tag.setBoolean("kisword_active", true);
            } else {
                player.addChatMessage(new ChatComponentText(
                    StatCollector.translateToLocalFormatted("item.hopesword.insufficient_energy", playerEnergy, requiredEnergy)
                ));
            }
        }
        return stack;
    }

    @Override public int getMaxItemUseDuration(ItemStack stack) { return 72000; }
    @Override public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.block; }
    @Override public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.hopesword.desc1"));
        list.add(StatCollector.translateToLocal("item.hopesword.desc2"));
    }
    @Override public float func_150931_i() { return 1000.0F; }
    public float getDamageVsEntity() { return 1000.0F; }
    public net.minecraft.item.Item.ToolMaterial getToolMaterial() { return ToolMaterial.EMERALD; }
}
