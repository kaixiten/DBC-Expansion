package com.DBCExpansion.dbcexpansion.client.renderer.block;

import com.DBCExpansion.dbcexpansion.block.DBCExMaterial;
import com.DBCExpansion.dbcexpansion.entity.EntityGTDragon;
import com.DBCExpansion.dbcexpansion.registry.ItemRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.Random;

public class GTDragonBlock extends BlockContainer {
    private Class GTDragonBlockTile;

    int port1;

    public GTDragonBlock() {
        super(DBCExMaterial.dragonblock);
        this.port1 = 0;
        this.GTDragonBlockTile = GTDragonBlockTile.class;
        setHardness(0.1F);
        float var4 = 0.2F;
        setBlockBounds(0.5F - var4, 0.2F - var4, 0.5F - var4, 0.5F + var4, 0.2F + var4, 0.5F + var4);
    }
    public void registerIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon("dbcexpansion:GTDragonBlock.png)");
    }

    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        Item item = ItemRegistry.ItemGTDragonBlock;
        Block block = (item instanceof net.minecraft.item.ItemBlock && !isFlowerPot()) ? Block.getBlockFromItem(item) : (Block)this;
        return new ItemStack(item, 1, block.getDamageValue(world, x, y, z));
    }

    @SideOnly(Side.CLIENT)
    public Item getItem(World p_149694_1_, int p_149694_2_, int p_149694_3_, int p_149694_4_) {
        return ItemRegistry.ItemGTDragonBlock;
    }

    public Item getItemDropped(int p_149650_1_, Random p_149650_2_, int p_149650_3_) {
        return ItemRegistry.ItemGTDragonBlock;
    }

    public int quanityDropped(Random random) {
        return 1;
    }

    public int getRenderType() {
        return -1;
    }

    public boolean isOpaqueCube() {
        return false;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int i, int j, int k) {
        return null;
    }

    public int tickRate() {
        return 1;
    }

    public void updateTick(World par1World, int par2, int par3, int par4, Random par5Random) {}

    public void onEntityCollidedWithBlock(World par1World, int par2, int par3, int par4, Entity entity) {
        if (entity.ridingEntity == null && entity.riddenByEntity == null && entity instanceof EntityPlayerMP) {
            EntityPlayerMP thePlayer = (EntityPlayerMP)entity;
            this.port1++;
        }
    }

    public boolean onBlockActivated(World par1World, int par2, int par3, int par4, EntityPlayer player, int i, float f, float g, float t) {
        TileEntity tile_entity = par1World.getTileEntity(par2, par3, par4);
        if (tile_entity == null || player.isSneaking())
            return false;
        if (!par1World.isRemote)
            if (par1World.getBlock(par2 + 1, par3, par4) == this) {
                if (par1World.getBlock(par2 + 1, par3, par4 + 1) == this &&
                    par1World.getBlock(par2 + 1, par3, par4 - 1) == this &&
                    par1World.getBlock(par2 - 1, par3, par4) == this &&
                    par1World.getBlock(par2 - 1, par3, par4 - 1) == this &&
                    par1World.getBlock(par2 - 1, par3, par4 + 1) == this) {
                    if (!par1World.isRemote) {
                        EntityGTDragon Dragon = new EntityGTDragon(par1World);
                        // 使用玩家的真实朝向计算生成位置
                        Vec3 lookVec = player.getLookVec();
                        double spawnX = player.posX + lookVec.xCoord * 6;
                        double spawnY = player.posY + lookVec.yCoord * 6;
                        double spawnZ = player.posZ + lookVec.zCoord * 6;

                        // 计算神龙应该面向玩家的角度
                        double dx = player.posX - spawnX;
                        double dz = player.posZ - spawnZ;
                        float dragonYaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;

                        Dragon.setLocationAndAngles(spawnX, spawnY, spawnZ, dragonYaw, 0.0F);
                        par1World.spawnEntityInWorld((Entity)Dragon);
                        par1World.playSoundEffect(spawnX, spawnY, spawnZ, "jinryuudragonbc:dragon.makeone", 1.0F, 1.0F);
                    }
                    par1World.setBlock(par2 + 1, par3, par4, Blocks.air);
                    par1World.setBlock(par2 + 1, par3, par4 + 1, Blocks.air);
                    par1World.setBlock(par2 + 1, par3, par4 - 1, Blocks.air);
                    par1World.setBlock(par2 - 1, par3, par4, Blocks.air);
                    par1World.setBlock(par2 - 1, par3, par4 - 1, Blocks.air);
                    par1World.setBlock(par2 - 1, par3, par4 + 1, Blocks.air);
                    par1World.setBlock(par2, par3, par4, Blocks.air);
                }
            } else if (par1World.getBlock(par2, par3, par4 + 1) == this &&
                par1World.getBlock(par2 + 1, par3, par4 + 1) == this &&
                par1World.getBlock(par2 + 1, par3, par4 - 1) == this &&
                par1World.getBlock(par2, par3, par4 - 1) == this &&
                par1World.getBlock(par2 - 1, par3, par4 - 1) == this &&
                par1World.getBlock(par2 - 1, par3, par4 + 1) == this) {
                if (!par1World.isRemote) {
                    EntityGTDragon Dragon = new EntityGTDragon(par1World);
                    // 使用玩家的真实朝向计算生成位置
                    Vec3 lookVec = player.getLookVec();
                    double spawnX = player.posX + lookVec.xCoord * 6;
                    double spawnY = player.posY + lookVec.yCoord * 6;
                    double spawnZ = player.posZ + lookVec.zCoord * 6;

                    // 计算神龙应该面向玩家的角度
                    double dx = player.posX - spawnX;
                    double dz = player.posZ - spawnZ;
                    float dragonYaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;

                    Dragon.setLocationAndAngles(spawnX, spawnY, spawnZ, dragonYaw, 0.0F);
                    par1World.spawnEntityInWorld((Entity)Dragon);
                    par1World.playSoundEffect(spawnX, spawnY, spawnZ, "jinryuudragonbc:dragon.makeone", 1.0F, 1.0F);
                }
                par1World.setBlock(par2, par3, par4 + 1, Blocks.air);
                par1World.setBlock(par2 + 1, par3, par4 + 1, Blocks.air);
                par1World.setBlock(par2 + 1, par3, par4 - 1, Blocks.air);
                par1World.setBlock(par2, par3, par4 - 1, Blocks.air);
                par1World.setBlock(par2 - 1, par3, par4 - 1, Blocks.air);
                par1World.setBlock(par2 - 1, par3, par4 + 1, Blocks.air);
                par1World.setBlock(par2, par3, par4, Blocks.air);
            }
        return true;
    }

    public void breakBlock(World world, int x, int y, int z, Block i, int j) {
        super.breakBlock(world, x, y, z, i, j);
    }

    public TileEntity createNewTileEntity(World p_149915_1_, int p_149915_2_) {
        return (TileEntity)new GTDragonBlockTile();
    }
}
