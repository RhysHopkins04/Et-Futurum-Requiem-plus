package efrtest;

import com.mojang.authlib.GameProfile;
import ganymedes01.etfuturum.ModBlocks;
import ganymedes01.etfuturum.ModernMapParityBlocks;
import ganymedes01.etfuturum.blocks.BlockWoodSign;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.common.util.ForgeDirection;

import java.util.UUID;

import static efrtest.EarthImportContracts.check;

public final class WoodSignProbe {
    private static final int X = -182, Y = 276, Z = 146;

    public static void run(WorldServer world) {
        FakePlayer player = FakePlayerFactory.get(world, new GameProfile(
                UUID.fromString("11000000-0000-0000-0000-000000000051"), "WoodSignProbe"));
        player.capabilities.allowEdit = true;
        int families = 0;
        for (ModBlocks entry : ModBlocks.VALUES) {
            if (!(entry.get() instanceof BlockWoodSign)) continue;
            BlockWoodSign sign = (BlockWoodSign) entry.get();
            if (!sign.standing || !entry.isEnabled()) continue;
            checkFamily(world, player, sign, sign.getWallSign());
            families++;
        }
        check(families == 10, "missing EFR sign families");
        checkFamily(world, player, ModernMapParityBlocks.PALE_OAK_SIGN.get(), ModernMapParityBlocks.PALE_OAK_WALL_SIGN.get());
        checkRestart(world, player);
        System.out.println("WOOD_SIGNS PASSED: 11 families, 16 rotations and 4 wall faces each, support, collision, drops and save data");
    }

    // Metadata 4 previously meant "wall" even on the standing block. Keep both
    // forms side by side at that value and check them again on the next server boot.
    private static void checkRestart(WorldServer world, FakePlayer player) {
        int x = X + 5;
        Block standing = ModernMapParityBlocks.PALE_OAK_SIGN.get();
        Block wall = ModernMapParityBlocks.PALE_OAK_WALL_SIGN.get();
        if (world.getBlock(x, Y, Z) == Blocks.gold_block) {
            for (int side : new int[]{1, 4}) {
                int sx = side == 1 ? x : x - 1, sy = side == 1 ? Y + 1 : Y;
                check(world.getBlock(sx, sy, Z) == (side == 1 ? standing : wall)
                        && world.getBlockMetadata(sx, sy, Z) == 4, "sign state lost on restart");
                check(ModernMapParityBlocks.isPaleOakWallSign(world, sx, sy, Z, 4) == (side == 4),
                        "standing rotation and wall face confused on restart");
                TileEntityWoodSign sign = (TileEntityWoodSign) world.getTileEntity(sx, sy, Z);
                check(("side " + side).equals(sign.getText(false)[0]), "sign text lost on restart");
            }
            System.out.println("WOOD_SIGN_RESTART PASSED");
            return;
        }
        world.setBlock(x, Y, Z, Blocks.gold_block);
        player.rotationYaw = -90;
        for (int side : new int[]{1, 4}) {
            check(new ItemStack(standing).tryPlaceItemIntoWorld(player, world, x, Y, Z, side, .5F, .5F, .5F),
                    "sign restart fixture placement");
            TileEntityWoodSign sign = (TileEntityWoodSign) world.getTileEntity(side == 1 ? x : x - 1, side == 1 ? Y + 1 : Y, Z);
            sign.setText(false, new String[]{"side " + side});
        }
    }

    private static void checkFamily(WorldServer world, FakePlayer player, Block standing, Block wall) {
        Item item = standing.getItemDropped(0, world.rand, 0);
        for (int i = 0; i < 20; i++) {
            int side = i < 16 ? 1 : i - 14;
            ForgeDirection face = ForgeDirection.getOrientation(side);
            int x = X + face.offsetX, y = Y + face.offsetY, z = Z + face.offsetZ;
            Block expected = side == 1 ? standing : wall;
            int meta = side == 1 ? i : side;
            String name = Block.blockRegistry.getNameForObject(expected) + "@" + meta;
            world.setBlock(X, Y, Z, Blocks.stone);
            player.rotationYaw = i * 22.5F - 180F;
            ItemStack stack = new ItemStack(item, 2);
            check(stack.tryPlaceItemIntoWorld(player, world, X, Y, Z, side, .5F, .5F, .5F), "placement " + name);
            check(world.getBlock(x, y, z) == expected && world.getBlockMetadata(x, y, z) == meta, "wrong orientation " + name);
            check(!stack.tryPlaceItemIntoWorld(player, world, X, Y, Z, side, .5F, .5F, .5F) && stack.stackSize == 1, "occupied " + name);
            check(expected.getCollisionBoundingBoxFromPool(world, x, y, z) == null, "solid " + name);
            check(expected.getItemDropped(meta, world.rand, 0) == item, "wrong drop " + name);
            TileEntityWoodSign tile = (TileEntityWoodSign) world.getTileEntity(x, y, z);
            check(tile.getBlockMetadata() == meta && tile.getBlockType() == expected, "stale tile " + name);
            double angle = Math.toRadians(meta * 22.5);
            double dx = side == 1 ? -Math.sin(angle) : face.offsetX;
            double dz = side == 1 ? Math.cos(angle) : face.offsetZ;
            player.setPosition(x + .5 + dx, y, z + .5 + dz);
            check(!BlockWoodSign.isBackSide(player, x, z, meta, side == 1), "wrong front " + name);
            player.setPosition(x + .5 - dx, y, z + .5 - dz);
            check(BlockWoodSign.isBackSide(player, x, z, meta, side == 1), "wrong back " + name);
            tile.setText(false, new String[]{"front"});
            tile.setText(true, new String[]{"back"});
            NBTTagCompound data = new NBTTagCompound();
            tile.writeToNBT(data);
            tile.readFromNBT(data);
            check("front".equals(tile.getText(false)[0]) && "back".equals(tile.getText(true)[0]), "text " + name);
            if (standing == ModernMapParityBlocks.PALE_OAK_SIGN.get()) {
                check(ModernMapParityBlocks.isPaleOakWallSign(world, x, y, z, meta) == (side != 1), "saved form " + name);
                if (side == 1 && meta >= 2 && meta <= 5) {
                    data.removeTag("SeparateWallSign");
                    tile.readFromNBT(data);
                    check(ModernMapParityBlocks.isPaleOakWallSign(world, x, y, z, meta), "old wall " + name);
                    data.setBoolean("SeparateWallSign", true);
                    tile.readFromNBT(data);
                }
            }
            expected.setBlockBoundsBasedOnState(world, x, y, z);
            double cx = (expected.getBlockBoundsMinX() + expected.getBlockBoundsMaxX()) / 2;
            double cz = (expected.getBlockBoundsMinZ() + expected.getBlockBoundsMaxZ()) / 2;
            check(cx == .5 - face.offsetX * .4375 && cz == .5 - face.offsetZ * .4375, "outline " + name);
            world.setBlockToAir(X, Y, Z);
            check(world.isAirBlock(x, y, z), "floating " + name);
        }
    }
}
