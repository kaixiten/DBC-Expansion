// 文件路径: com/DBCExpansion/dbcexpansion/util/DetectionUtils.java
package com.DBCExpansion.dbcexpansion.util;


import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.List;

public class DetectionUtils {

    private static final double DETECTION_RADIUS = 100.0;
    public static void detectPlayersAndSetGlobalFlag(Entity entity) {
        if (entity == null || entity.worldObj == null || !entity.worldObj.isRemote) {
            return;
        }

        World world = entity.worldObj;
        double x = entity.posX;
        double y = entity.posY;
        double z = entity.posZ;

        AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
            x - DETECTION_RADIUS, y - DETECTION_RADIUS, z - DETECTION_RADIUS,
            x + DETECTION_RADIUS, y + DETECTION_RADIUS, z + DETECTION_RADIUS
        );

        List<EntityPlayer> nearbyPlayers = world.getEntitiesWithinAABB(EntityPlayer.class, aabb);

        if (!nearbyPlayers.isEmpty()) {
        }
    }
}
