package com.DBCExpansion.dbcexpansion.item;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import com.DBCExpansion.dbcexpansion.buff.DBCExpansioneffect;
import com.DBCExpansion.dbcexpansion.buff.DimensionSword;
import com.DBCExpansion.dbcexpansion.config.Configeffects;
import kamkeel.npcdbc.controllers.DBCEffectController;
import kamkeel.npcdbc.data.effects.AddonEffect;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.util.EnumHelper;
import noppes.npcs.controllers.CustomEffectController;
import noppes.npcs.controllers.data.EffectKey;
import noppes.npcs.controllers.data.PlayerEffect;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

import java.util.List;
import java.util.WeakHashMap;
import java.util.Map;

public class DimensionSwordItem extends ItemSword implements IAnimatable {
    private final AnimationFactory factory = new AnimationFactory(this);
    private static final Map<ItemStack, Boolean> LAST_ACTIVE_STATE = new WeakHashMap<>();

    public static final Item.ToolMaterial DIMENSION_MATERIAL = EnumHelper.addToolMaterial(
        "DIMENSION", 3, -1, 8.0F, -4.0F, 10
    );

    public DimensionSwordItem() {
        super(DIMENSION_MATERIAL);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("dimension_sword");
        this.setTextureName("dbcexpansion:dimension_sword");
    }

    /**
     * 注册动画控制器
     */
    @Override
    public void onUpdate(ItemStack stack, World world, net.minecraft.entity.Entity entity, int slot, boolean isSelected) {
        if (world.isRemote) return;
        if (!(entity instanceof EntityPlayer player)) return;

        // 确保 NBT 存在
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        NBTTagCompound tag = stack.getTagCompound();
        boolean swordActive = tag.getBoolean("active");

        boolean hasEffect = DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.DimensionSword);

        if (isSelected) {
            // 拿着这把剑时：同步效果状态
            if (swordActive != hasEffect) {
                if (swordActive) {
                    DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.DimensionSword);
                } else {
                    if (hasEffect) {
                        AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.DimensionSword);
                        if (effect instanceof DimensionSword) {
                            ((DimensionSword) effect).forceEnd(player);
                        }
                        DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.DimensionSword);
                    }
                }
            }
        } else {
            // 没有拿着这把剑，但这把剑之前是激活状态 → 立刻移除效果（和 Brave/Z 完全一致）
            if (swordActive && hasEffect) {
                AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.DimensionSword);
                if (effect instanceof DimensionSword) {
                    ((DimensionSword) effect).forceEnd(player);
                }
                DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.DimensionSword);
                tag.setBoolean("active", false);   // 重置这把剑的状态
            }
        }
    }

    // ==================== checkAndRemoveEffect（已优化为独立状态）===================
    public static void checkAndRemoveEffect(EntityPlayer player) {
        ItemStack heldItem = player.getHeldItem();

        boolean holdingActive = (
            heldItem != null
                && heldItem.getItem() instanceof DimensionSwordItem
                && heldItem.hasTagCompound()
                && heldItem.getTagCompound().getBoolean("active")
        );

        if (!holdingActive && DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.DimensionSword)) {

            AddonEffect effect = DBCEffectController.getInstance()
                .get(DBCExpansioneffect.DimensionSword);

            if (effect instanceof DimensionSword) {
                ((DimensionSword) effect).forceEnd(player);
            }

            DBCEffectController.getInstance()
                .removeEffect(player, DBCExpansioneffect.DimensionSword);
        }
    }

    @Override
    public void registerControllers(AnimationData data) {
        data.addAnimationController(new AnimationController<>(this, "controller", 0, this::predicate));
    }

    private <P extends ItemSword & IAnimatable> PlayState predicate(AnimationEvent<P> event) {
        ItemStack stack = null;
        if (event.getExtraDataOfType(ItemStack.class) != null && !event.getExtraDataOfType(ItemStack.class).isEmpty()) {
            stack = event.getExtraDataOfType(ItemStack.class).get(0);
        }
        if (stack == null) return PlayState.CONTINUE;

        boolean active = stack.hasTagCompound() && stack.getTagCompound().getBoolean("active");

        if (stack.hasTagCompound() && stack.getTagCompound().getBoolean("displayForced")) {
            if (active) {
                event.getController().setAnimation(new AnimationBuilder().addAnimation("sword", true));
            }
            LAST_ACTIVE_STATE.put(stack, active);
            return PlayState.CONTINUE;
        }

        Boolean lastActive = LAST_ACTIVE_STATE.get(stack);
        if (lastActive == null) lastActive = !active;

        AnimationController<?> controller = event.getController();

        if (active != lastActive) {
            if (active) {
                controller.markNeedsReload(); // ⭐ 核心
                controller.setAnimation(new AnimationBuilder()
                    .addAnimation("bian", false)
                    .addAnimation("sword", true)
                );
            } else {
                controller.markNeedsReload(); // ⭐ 核心
                controller.setAnimation(new AnimationBuilder()
                    .addAnimation("bian2", false)
                    .addAnimation("item", true)
                );
            }
        }

        LAST_ACTIVE_STATE.put(stack, active);
        return PlayState.CONTINUE;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        NBTTagCompound tag = stack.getTagCompound();
        boolean isActive = tag.getBoolean("active");

        if (isActive) {
            AddonEffect effect = DBCEffectController.getInstance().get(DBCExpansioneffect.DimensionSword);
            if (effect instanceof DimensionSword) ((DimensionSword) effect).forceEnd(player);
            if (DBCEffectController.getInstance().hasEffect(player, DBCExpansioneffect.DimensionSword)) {
                DBCEffectController.getInstance().removeEffect(player, DBCExpansioneffect.DimensionSword);
            }
            tag.setBoolean("active", false);
        } else {
            DBCEffectController.getInstance().applyEffect(player, DBCExpansioneffect.DimensionSword);
            tag.setBoolean("active", true);
        }
        player.inventory.markDirty();
        return stack;
    }


    @Override
    public AnimationFactory getFactory() { return this.factory; }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) { return EnumAction.none; }

    @Override
    public float func_150931_i() { return 0.0F; }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        if (player == null || player.worldObj == null) return;

        int effectId = DBCExpansioneffect.DimensionSword;
        int dbcIndex = DBCEffectController.DBC_EFFECT_INDEX;
        EffectKey eKey = new EffectKey(effectId, dbcIndex);

        PlayerEffect effect =
            CustomEffectController.getInstance().getPlayerEffects(player).get(eKey);

        float kiDebt = 0.0f;
        float bodyDebt = 0.0f;

        String kKey = "DBCExp_DS_KiDebt_" + dbcIndex;
        String bKey = "DBCExp_DS_BodyDebt_" + dbcIndex;

        if (effect != null && player.worldObj.isRemote) {
            // ===== 客户端预测 =====
            float drainPerSecond = Math.abs(Configeffects.getDimensionSwordKiDrain());
            int elapsedTicks = Math.max(0, 3600 - effect.duration);
            float total = (elapsedTicks / 20.0f) * drainPerSecond;

            kiDebt = Math.min(total, 100.0f);
            bodyDebt = Math.max(0.0f, total - 100.0f);
        } else {
            // ===== 服务端 / fallback =====
            if (player.getEntityData().hasKey(kKey)) kiDebt = player.getEntityData().getFloat(kKey);
            if (player.getEntityData().hasKey(bKey)) bodyDebt = player.getEntityData().getFloat(bKey);
        }

        float penaltyFactor = 1.2f;
        float finalKi = kiDebt * penaltyFactor;
        float finalBody = bodyDebt * penaltyFactor;
        float totalFinal = finalKi + finalBody;

        // ===== 描述 =====
        list.add(StatCollector.translateToLocal("item.dimension_sword.desc1"));
        list.add(StatCollector.translateToLocal("item.dimension_sword.desc2"));

        // ===== 数值（完全走语言文件）=====
        list.add(formatDebt("item.dimension_sword.desc3", kiDebt, finalKi, true));

        if (kiDebt >= 100.0f || bodyDebt > 0.1f) {
            list.add(formatDebt("item.dimension_sword.desc4", bodyDebt, finalBody, false));
        }

        // ===== 阶段 =====
        list.add(StatCollector.translateToLocal(
            kiDebt < 100.0f
                ? "item.dimension_sword.desc5"
                : "item.dimension_sword.desc6"
        ));
        // ===== 风险 =====
        if (totalFinal >= 100.0f) {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc10"));
        } else if (totalFinal >= 75.0f) {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc9"));
        } else if (totalFinal >= 40.0f) {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc8"));
        } else {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc7"));
        }

        // ===== 提示 =====
        if (totalFinal >= 100.0f) {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc11"));
        } else if (totalFinal > 1.0f) {
            list.add(StatCollector.translateToLocal("item.dimension_sword.desc12"));
        }
    }

    private String formatDebt(String key, float raw, float fin, boolean ki) {
        String bar = getBar(fin, 4);

        String color;
        if (fin >= 100) color = "§4§l";
        else if (fin >= 50) color = "§c";
        else color = ki ? "§e" : "§6";

        return StatCollector.translateToLocalFormatted(
            key,
            bar + " " + color + String.format("%.1f%%", raw) + "§r",
            String.format("%.1f", fin)
        );
    }
    private String getBar(float value, int length) {
        float ratio = Math.min(value, 100f) / 100f;
        int filled = (int)(ratio * length);

        StringBuilder bar = new StringBuilder();

        for (int i = 0; i < length; i++) {
            if (i < filled) {
                bar.append(getGradientColor(ratio)).append("█");
            } else {
                bar.append("§8░");
            }
        }

        bar.append("§r");
        return bar.toString();
    }

    // ===== 渐变颜色（§c → §4）=====
    private String getGradientColor(float ratio) {
        if (ratio >= 1.0f) return "§4§l";
        if (ratio >= 0.75f) return "§4";
        if (ratio >= 0.5f) return "§c";
        if (ratio >= 0.25f) return "§6";
        return "§e";
    }
}
