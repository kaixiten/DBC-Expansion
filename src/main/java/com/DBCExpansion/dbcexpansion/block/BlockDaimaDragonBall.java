package com.DBCExpansion.dbcexpansion.block;


import com.DBCExpansion.dbcexpansion.DBCExpansion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
public class BlockDaimaDragonBall extends Block {
    protected int maxStackSize = 3;

    public BlockDaimaDragonBall setMaxStackSize(int par1) {
        this.maxStackSize = par1;
        return this;
    }

    public int getItemStackLimit() {
        return this.maxStackSize;
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon("dbcexpansion:DaimaDragonBlock.png");
    }

    public BlockDaimaDragonBall(int par1) {
        super(DBCExMaterial.dragonblock);
        setTickRandomly(true);
        setHardness(0.1F);
        float var4 = 0.4F;
        setBlockBounds(0.5F - var4, 0.4F - var4, 0.5F - var4, 0.5F + var4, 0.4F + var4, 0.5F + var4);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
    }

    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int i, float f, float g, float t) {
        TileEntity tile_entity = world.getTileEntity(x, y, z);
        if (tile_entity == null || player.isSneaking())
            return false;
        if (!world.isRemote) {
            World par1World = world;
            boolean isHorizontal = par1World.getBlock(x + 1, y, z) == this && par1World.getBlock(x - 1, y, z) == this;
            boolean isVertical = par1World.getBlock(x, y, z + 1) == this && par1World.getBlock(x, y, z - 1) == this;

            // 只要满足横向或纵向其中之一即可
            if (isHorizontal || isVertical) {
            }
        }
        return true;
    }

    public void updateTick(World par1World, int par2, int par3, int par4, Random par5Random) {
        if (!par1World.isRemote) {
            boolean isHorizontal = par1World.getBlock(par2 + 1, par3, par4) == this && par1World.getBlock(par2 - 1, par3, par4) == this;
            boolean isVertical = par1World.getBlock(par2, par3, par4 + 1) == this && par1World.getBlock(par2, par3, par4 - 1) == this;
            if (isHorizontal || isVertical) {
            }
        }
    }

    public void addCreativeItems(ArrayList<ItemStack> itemList) {
        itemList.add(new ItemStack(this, 1));
    }

    public int quantityDroppedWithBonus(int par1, Random par2Random) {
        return MathHelper.clamp_int(quantityDropped(par2Random) + par2Random.nextInt(par1 + 1), 1, 1);
    }

    public int quantityDropped(Random par1Random) {
        return 2 + par1Random.nextInt(3);
    }

    public AxisAlignedBB getCollisionBoundingBoxFromPool(World par1World, int par2, int par3, int par4) {
        return null;
    }

    public boolean renderAsNormalBlock() {
        return false;
    }

    public int getRenderType() {
        return 0;
    }

    public boolean isOpaqueCube() {
        return false;
    }
}
