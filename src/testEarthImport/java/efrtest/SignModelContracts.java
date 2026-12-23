package efrtest;

import ganymedes01.etfuturum.ModernMapParityBlocks;
import ganymedes01.etfuturum.client.model.ModernJsonModelBridge;
import ganymedes01.etfuturum.client.model.ModernJsonModelBridge.Model;
import ganymedes01.etfuturum.client.model.ModernJsonModelBridge.PreparedModels;
import ganymedes01.etfuturum.client.model.ModernJsonModelBridge.Vertex;
import net.minecraftforge.common.util.ForgeDirection;

import java.lang.reflect.Method;

import static efrtest.EarthImportContracts.check;

/** Check the baked vertices without needing an OpenGL context or resource pack. */
public final class SignModelContracts {
    public static void run() throws Exception {
        Method prepare = ModernJsonModelBridge.class.getDeclaredMethod("prepareDynamicBlockModels",
                ModernMapParityBlocks.class, PreparedModels.class);
        prepare.setAccessible(true);
        PreparedModels standing = new PreparedModels(), wall = new PreparedModels();
        prepare.invoke(null, ModernMapParityBlocks.PALE_OAK_SIGN, standing);
        prepare.invoke(null, ModernMapParityBlocks.PALE_OAK_WALL_SIGN, wall);
        for (int meta = 0; meta < 16; meta++) {
            Model model = standing.facingModels[meta];
            check(model != null && model.quads.size() == 12, "missing standing sign board/post " + meta);
            double angle = meta * Math.PI / 8;
            for (int i = 0; i < 6; i++) {
                for (Vertex v : model.quads.get(i).vertices) {
                    double depth = -(v.x - .5) * Math.sin(angle) + (v.z - .5) * Math.cos(angle);
                    check(Math.abs(Math.abs(depth) - 1D / 24) < 1e-6, "standing sign rotation " + meta);
                }
            }
        }
        for (int side = 2; side <= 5; side++) {
            ForgeDirection face = ForgeDirection.getOrientation(side);
            Model model = wall.facingModels[side];
            check(model != null && model.quads.size() == 6, "wrong wall sign board " + side);
            for (ModernJsonModelBridge.Quad quad : model.quads) {
                for (Vertex v : quad.vertices) {
                    double depth = .5 + (v.x - .5) * face.offsetX + (v.z - .5) * face.offsetZ;
                    check(depth > 0 && depth < .125 && v.y >= .28125 && v.y <= .78125,
                            "wall sign outside selection box " + side);
                }
            }
        }
        System.out.println("SIGN_MODELS PASSED: all 16 standing angles and 4 wall selection boxes");
    }
}
