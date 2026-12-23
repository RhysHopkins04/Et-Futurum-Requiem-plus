package ganymedes01.etfuturum.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import ganymedes01.etfuturum.ModernMapParityBlocks;
import ganymedes01.etfuturum.client.gui.inventory.GuiEditWoodSign;
import ganymedes01.etfuturum.tileentities.TileEntityWoodSign;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.tileentity.TileEntity;

public class WoodSignOpenHandler implements IMessageHandler<WoodSignOpenMessage, IMessage> {

	@SideOnly(Side.CLIENT)
	@Override
	public IMessage onMessage(WoodSignOpenMessage message, MessageContext ctx) {
		Client.open(message, ctx);
		return null;
	}

	// Forge constructs the handler on both sides. Keep the generated lambda
	// and its client-only parameter types off the class the server loads.
	@SideOnly(Side.CLIENT)
	private static final class Client {
		private static void open(WoodSignOpenMessage message, MessageContext ctx) {
			Minecraft client = Minecraft.getMinecraft();
			NetHandlerPlayClient owner = ctx.getClientHandler();
			WorldClient world = client.theWorld;
			// A multiplayer packet can arrive while the HUD is being drawn.
			client.func_152344_a(() -> {
				if (world == null || client.theWorld != world || client.getNetHandler() != owner) return;
				if (!world.blockExists(message.tileX, message.tileY, message.tileZ)) return;
				TileEntity tileEntity = world.getTileEntity(message.tileX, message.tileY, message.tileZ);

				// The editor packet can arrive before the block change. Use the right
				// renderer for the detached preview and never mark a stale world tile dirty.
				Block block = Block.getBlockById(message.id);
				if (!(tileEntity instanceof TileEntityWoodSign) || tileEntity.getBlockType() != block) {
					tileEntity = ModernMapParityBlocks.fromBlock(block) != null
							? new ModernMapParityBlocks.ParitySignTileEntity() : new TileEntityWoodSign();
					tileEntity.blockType = block;
					tileEntity.setWorldObj(world);
					tileEntity.xCoord = message.tileX;
					tileEntity.yCoord = message.tileY;
					tileEntity.zCoord = message.tileZ;
				}

				client.displayGuiScreen(new GuiEditWoodSign((TileEntityWoodSign) tileEntity, message.back));
			});
		}
	}
}
