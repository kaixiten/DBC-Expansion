package com.DBCExpansion.dbcexpansion.gui;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public class GuiHandler implements IGuiHandler {
    public static final int GUI_DAIMA_PORUNGA = 0;
    public static final int GUI_SHENRON = 1;
    public static final int GUI_BLACK_STAR_SHENRON = 2;
    public static final int GUI_PORUNGA = 3;

    @Override
    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        switch (ID) {
            case GUI_DAIMA_PORUNGA:
                return new UnifiedGuiReward(UnifiedGuiReward.DragonType.DAIMA_PORUNGA);
            case GUI_SHENRON:
                return new UnifiedGuiReward(UnifiedGuiReward.DragonType.SHENRON);
            case GUI_BLACK_STAR_SHENRON:
                return new UnifiedGuiReward(UnifiedGuiReward.DragonType.BLACK_STAR_SHENRON);
            case GUI_PORUNGA:
                return new UnifiedGuiReward(UnifiedGuiReward.DragonType.PORUNGA);
            default:
                return null;
        }
    }
}
