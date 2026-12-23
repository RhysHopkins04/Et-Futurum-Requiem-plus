package ganymedes01.etfuturum.blocks.itemblocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.EtFuturum;
import ganymedes01.etfuturum.ModernMapParityBlocks;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.configuration.configs.ConfigSounds;
import ganymedes01.etfuturum.network.WoodSignOpenMessage;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemBlockSign extends ItemBlock {
	public ItemBlockSign(Block sign) {
		super(sign);
		if (!(sign instanceof BlockWoodSign) && sign != ModernMapParityBlocks.PALE_OAK_SIGN.get()
				&& sign != ModernMapParityBlocks.PALE_OAK_WALL_SIGN.get()) {
			throw new IllegalArgumentException("Expected a wooden sign");
		}
	}

	// PlayerControllerMP checks this before it even sends the placement packet.
	@Override
	@SideOnly(Side.CLIENT)
	public boolean func_150936_a(World world, int x, int y, int z, int side, EntityPlayer player, ItemStack stack) {
		return canPlace(placementBlock(side), stack, player, world, x, y, z, side);
	}

	private Block placementBlock(int side) {
		if (field_150939_a instanceof BlockWoodSign) {
			return side == 1 ? field_150939_a : ((BlockWoodSign) field_150939_a).getWallSign();
		}
		return side == 1 ? ModernMapParityBlocks.PALE_OAK_SIGN.get() : ModernMapParityBlocks.PALE_OAK_WALL_SIGN.get();
	}

	private static boolean canPlace(Block block, ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side) {
		if (block == null || stack.stackSize <= 0 || side < 1 || side > 5 || !world.getBlock(x, y, z).getMaterial().isSolid()) return false;
		ForgeDirection face = ForgeDirection.getOrientation(side);
		x += face.offsetX;
		y += face.offsetY;
		z += face.offsetZ;
		return y >= 0 && y < world.getHeight() && player.canPlayerEdit(x, y, z, side, stack)
				&& world.getBlock(x, y, z).isReplaceable(world, x, y, z) && block.canPlaceBlockAt(world, x, y, z);
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
			float hitX, float hitY, float hitZ) {
		return placeSign(placementBlock(side), stack, player, world, x, y, z, side);
	}

	/** Both the legacy sign items and the newer ItemBlocks publish the final form in one write. */
	public static boolean placeSign(Block block, ItemStack stack, EntityPlayer player, World world,
			int x, int y, int z, int side) {
		if (!canPlace(block, stack, player, world, x, y, z, side)) return false;
		ForgeDirection face = ForgeDirection.getOrientation(side);
		x += face.offsetX;
		y += face.offsetY;
		z += face.offsetZ;
		if (world.isRemote) return true;

		int meta = side == 1 ? MathHelper.floor_double((player.rotationYaw + 180.0F) / 22.5F + 0.5D) & 15 : side;
		if (!world.setBlock(x, y, z, block, meta, 3) || world.getBlock(x, y, z) != block) return false;
		if (ConfigSounds.fixSilentPlacing || !(block instanceof BlockWoodSign)) {
			world.playSoundEffect(x + 0.5D, y + 0.5D, z + 0.5D, block.stepSound.func_150496_b(),
					(block.stepSound.getVolume() + 1.0F) / 2.0F, block.stepSound.getPitch() * 0.8F);
		}
		--stack.stackSize;
		TileEntity tile = world.getTileEntity(x, y, z);
		if (tile instanceof TileEntityWoodSign && player instanceof EntityPlayerMP && ((EntityPlayerMP) player).playerNetServerHandler != null) {
			TileEntityWoodSign sign = (TileEntityWoodSign) tile;
			sign.func_145912_a(player);
			EtFuturum.networkWrapper.sendTo(new WoodSignOpenMessage(sign, Block.getIdFromBlock(block)), (EntityPlayerMP) player);
		}
		return true;
	}
}
