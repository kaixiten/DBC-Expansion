package com.DBCExpansion.dbcexpansion.item;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.buff.DBCExpansioneffect;
import com.DBCExpansion.dbcexpansion.buff.Weight;
import kamkeel.npcdbc.controllers.DBCEffectController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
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
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class ZSworditem extends ItemSword implements IAnimatable {
    public static final ToolMaterial BRAVE_MATERIAL = EnumHelper.addToolMaterial(
        "Z",
        3,
        -1,
        0.0F,
        996.0F,
        30
    );
    public AnimationFactory factory = new AnimationFactory(this);

    public ZSworditem() {
        super(BRAVE_MATERIAL);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("Z_sword");
        this.setTextureName("dbcexpansion:Z_sword");
        this.setMaxDamage(0); // 设置为不可损坏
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
        boolean active = tag.getBoolean("Weight_active");

        if (active) {
            // 关闭效果
            deactivateGravityEffect(player, stack);
            player.addChatMessage(new ChatComponentText(
                StatCollector.translateToLocalFormatted("item.Zsword.indication_Stop")));
        } else {
            // 激活效果
            activateGravityEffect(player, stack);
            player.addChatMessage(new ChatComponentText(
                StatCollector.translateToLocal("item.Zsword.indication_Weight")));
        }

        // 标记物品已更改，强制保存NBT
        stack.setItemDamage(stack.getItemDamage() + 1); // 触发NBT保存
        if (stack.getItemDamage() >= getMaxDamage()) {
            stack.setItemDamage(0);
        }

        return stack;
    }

    /**
     * 激活重力效果
     */
    private void activateGravityEffect(EntityPlayer player, ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        tag.setBoolean("Weight_active", true);

        // 使用 applyEffect 方法应用效果
        DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.Weight);

        // 同步所有同类型剑的状态
        syncAllSwordsState(player, true);
    }

    /**
     * 关闭重力效果
     */
    private void deactivateGravityEffect(EntityPlayer player, ItemStack stack) {
        NBTTagCompound tag = stack.getTagCompound();
        tag.setBoolean("Weight_active", false);

        // 移除效果
        DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Weight);

        // 同步所有同类型剑的状态
        syncAllSwordsState(player, false);
    }

    /**
     * 同步玩家所有剑的状态
     */
    private void syncAllSwordsState(EntityPlayer player, boolean active) {
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack inventoryStack = player.inventory.getStackInSlot(i);
            if (inventoryStack != null && inventoryStack.getItem() instanceof ZSworditem) {
                if (!inventoryStack.hasTagCompound()) {
                    inventoryStack.setTagCompound(new NBTTagCompound());
                }
                NBTTagCompound inventoryTag = inventoryStack.getTagCompound();
                if (inventoryTag.getBoolean("Weight_active") != active) {
                    inventoryTag.setBoolean("Weight_active", active);
                    // 触发NBT保存
                    inventoryStack.setItemDamage(inventoryStack.getItemDamage() + 1);
                    if (inventoryStack.getItemDamage() >= getMaxDamage()) {
                        inventoryStack.setItemDamage(0);
                    }
                }
            }
        }
    }

    /**
     * 重置剑的状态为关闭
     */
    public static void resetSwordState(EntityPlayer player) {
        boolean changed = false;
        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ZSworditem) {
                if (!stack.hasTagCompound()) {
                    stack.setTagCompound(new NBTTagCompound());
                }
                NBTTagCompound tag = stack.getTagCompound();
                if (tag.getBoolean("Weight_active")) {
                    tag.setBoolean("Weight_active", false);
                    // 触发NBT保存
                    stack.setItemDamage(stack.getItemDamage() + 1);
                    if (stack.getItemDamage() >= stack.getMaxDamage()) {
                        stack.setItemDamage(0);
                    }
                    changed = true;
                }
            }
        }
    }

    /**
     * 检查并同步剑的状态与效果状态
     */
    public static void checkAndSyncSwordState(EntityPlayer player) {
        boolean hasEffect = DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Weight);

        for (int i = 0; i < player.inventory.getSizeInventory(); i++) {
            ItemStack stack = player.inventory.getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ZSworditem) {
                if (!stack.hasTagCompound()) {
                    stack.setTagCompound(new NBTTagCompound());
                }
                NBTTagCompound tag = stack.getTagCompound();
                boolean swordActive = tag.getBoolean("Weight_active");

                // 如果剑的状态与效果状态不一致，同步剑的状态
                if (swordActive != hasEffect) {
                    tag.setBoolean("Weight_active", hasEffect);
                    // 触发NBT保存
                    stack.setItemDamage(stack.getItemDamage() + 1);
                    if (stack.getItemDamage() >= stack.getMaxDamage()) {
                        stack.setItemDamage(0);
                    }
                }
            }
        }
    }

    public static void checkAndRemoveEffect(EntityPlayer player) {
        ItemStack heldItem = player.getHeldItem();

        // 如果没拿着剑但有效果，就移除效果
        if (!(heldItem != null && heldItem.getItem() instanceof ZSworditem) &&
            DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Weight)) {
            DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.Weight);
        }
    }

    @Override
    public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean isSelected) {
        if (world.isRemote) return;

        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;

            // 定期检查状态同步（每5秒）
            if (player.ticksExisted % 100 == 0) {
                checkAndSyncSwordState(player);
            }

            // 检查是否有重力效果，如果没有就重置剑状态
            if (!DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.Weight)) {
                if (!stack.hasTagCompound()) {
                    stack.setTagCompound(new NBTTagCompound());
                }
                NBTTagCompound tag = stack.getTagCompound();
                if (tag.getBoolean("Weight_active")) {
                    tag.setBoolean("Weight_active", false);
                    // 触发NBT保存
                    stack.setItemDamage(stack.getItemDamage() + 1);
                    if (stack.getItemDamage() >= getMaxDamage()) {
                        stack.setItemDamage(0);
                    }
                }
            }
        }
    }

    // 重写NBT相关方法确保状态正确保存
    @Override
    public String getUnlocalizedName(ItemStack stack) {
        // 这有助于触发NBT保存
        if (stack.hasTagCompound()) {
            stack.getTagCompound(); // 访问NBT以触发保存
        }
        return super.getUnlocalizedName(stack);
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    // 工具提示
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.Zsword.desc"));
    }

    @Override
    public float func_150931_i() {
        return 1000.0F;
    }

    public float getDamageVsEntity() {
        return 1000.0F;
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 0, event -> {
            ItemStack stack = (ItemStack) event.getExtraDataOfType(ItemStack.class).get(0);
            if (stack == null) return PlayState.STOP;

            NBTTagCompound tag = stack.getTagCompound();
            boolean active = tag != null && tag.getBoolean("Weight_active");

            if (active) {
                // 播放循环动画
                event.getController().setAnimation(
                    new AnimationBuilder().loop("idle")
                );
                return PlayState.CONTINUE;
            } else {
                // 停止动画
                event.getController().clearAnimationCache();
                return PlayState.STOP;
            }
        }));
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }
}
