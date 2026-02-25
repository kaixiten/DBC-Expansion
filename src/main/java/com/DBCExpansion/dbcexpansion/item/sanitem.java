package com.DBCExpansion.dbcexpansion.item;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import software.bernie.geckolib3.core.IAnimatable;
import software.bernie.geckolib3.core.PlayState;
import software.bernie.geckolib3.core.builder.AnimationBuilder;
import software.bernie.geckolib3.core.controller.AnimationController;
import software.bernie.geckolib3.core.event.SoundKeyframeEvent;
import software.bernie.geckolib3.core.event.predicate.AnimationEvent;
import software.bernie.geckolib3.core.manager.AnimationData;
import software.bernie.geckolib3.core.manager.AnimationFactory;

public class sanitem extends Item implements IAnimatable {
    private final AnimationFactory factory = new AnimationFactory(this);

    public sanitem() {
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
        this.setUnlocalizedName("san");
    }

    // 🌧️ 根据环境自动播放不同动画
    private PlayState predicate(AnimationEvent<sanitem> event) {
        Minecraft mc = Minecraft.getMinecraft();

        if (mc.theWorld != null) {
            if (mc.theWorld.isRaining()) {
                event.getController().setAnimation(
                    new AnimationBuilder().addAnimation("yutian", true) // 雨天动画
                );
            } else {
                event.getController().setAnimation(
                    new AnimationBuilder().addAnimation("zhengchang", true) // 正常动画
                );
            }
        }
        return PlayState.CONTINUE;
    }

    @Override
    public void registerControllers(AnimationData data) {
        AnimationController<sanitem> controller =
            new AnimationController<>(this, "controller", 20, this::predicate);
        controller.registerSoundListener(this::soundListener);
        data.addAnimationController(controller);
    }

    private <ENTITY extends IAnimatable> void soundListener(SoundKeyframeEvent<ENTITY> event) {
        // 如果动画中定义了音效关键帧，可以在这里播放声音
        // 例如：Minecraft.getMinecraft().thePlayer.playSound("dbcexpansion:umbrella_open", 1.0F, 1.0F);
    }

    @Override
    public AnimationFactory getFactory() {
        return this.factory;
    }
    // 工具提示
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.sanitem.desc1"));
    }

    // ❌ 删除 onItemRightClick 动画触发逻辑（不需要点击）
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World worldIn, EntityPlayer player) {
        return super.onItemRightClick(stack, worldIn, player);
    }
}
