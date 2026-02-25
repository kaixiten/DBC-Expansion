package com.DBCExpansion.dbcexpansion.block;

import com.DBCExpansion.dbcexpansion.DBCExpansion;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import java.util.Random;

public class BlockGTDragonBall extends Block {
    protected int maxStackSize = 7;

    public BlockGTDragonBall setMaxStackSize(int par1) {
        this.maxStackSize = par1;
        return this;
    }

    public int getItemStackLimit() {
        return this.maxStackSize;
    }

    public BlockGTDragonBall() {
        super(DBCExMaterial.dragonblock);
        setTickRandomly(true);
        setHardness(0.1F);
        float var4 = 0.2F;
        setBlockBounds(0.5F - var4, 0.2F - var4, 0.5F - var4, 0.5F + var4, 0.2F + var4, 0.5F + var4);
        this.setCreativeTab(DBCExpansion.dbcexpansionItemGroup);
    }

    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister par1IconRegister) {
        this.blockIcon = par1IconRegister.registerIcon("dbcexpansion:GTDragonBlock.png");
    }

    public void updateTick(World par1World, int par2, int par3, int par4, Random par5Random) {
        if (!par1World.isRemote)
            if (par1World.getBlock(par2 + 1, par3, par4) == this) {
                if (par1World.getBlock(par2 + 1, par3, par4 + 1) == this &&
                    par1World.getBlock(par2 + 1, par3, par4 - 1) == this &&
                    par1World.getBlock(par2 - 1, par3, par4) == this &&
                    par1World.getBlock(par2 - 1, par3, par4 - 1) == this &&
                    par1World.getBlock(par2 - 1, par3, par4 + 1) == this);

            } else if (par1World.getBlock(par2, par3, par4 + 1) == this &&
                par1World.getBlock(par2 + 1, par3, par4 + 1) == this &&
                par1World.getBlock(par2 + 1, par3, par4 - 1) == this &&
                par1World.getBlock(par2, par3, par4 - 1) == this &&
                par1World.getBlock(par2 - 1, par3, par4 - 1) == this &&
                par1World.getBlock(par2 - 1, par3, par4 + 1) == this) {
            }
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
