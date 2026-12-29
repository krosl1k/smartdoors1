package com.example.doors;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.BlockPos;

class PanelRenderer extends TileEntitySpecialRenderer<TilePanel> {
    @Override
    public void render(TilePanel te, double x, double y, double z, float partial, int destroyStage, float alpha) {
        IBlockState state = getWorld().getBlockState(te.getPos());
        if (!(state.getBlock() instanceof BlockPanel)) return;
        BlockPanel block = (BlockPanel) state.getBlock();
        float t = te.progress(partial);
        float p = t * t * (3F - 2F * t); // мягкий разгон и торможение

        bindTexture(TextureMap.LOCATION_BLOCKS_TEXTURE);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 0.5, y, z + 0.5);
        GlStateManager.rotate(-state.getValue(BlockPanel.FACING).getHorizontalAngle(), 0F, 1F, 0F);
        GlStateManager.disableCull();
        if (block.garage) garage(te.getPos(), block, p);
        else if (block.sliding) sliding(te.getPos(), block, state.getValue(BlockPanel.FLIP), p);
        else door(te.getPos(), block, state.getValue(BlockPanel.FLIP), p);
        GlStateManager.enableCull();
        GlStateManager.popMatrix();
    }

    private void door(BlockPos pos, BlockPanel block, boolean flip, float p) {
        double hinge = flip ? 0.40625 : -0.40625;
        GlStateManager.translate(hinge, 0, -0.40625);
        GlStateManager.rotate((flip ? 90F : -90F) * p, 0F, 1F, 0F);
        GlStateManager.translate(-hinge, 0, 0.40625);

        TextureAtlasSprite wood = sprite("minecraft:blocks/planks_spruce");
        TextureAtlasSprite metal = sprite("minecraft:blocks/iron_block");
        boolean lower = getWorld().getBlockState(pos.up()).getBlock() == block;
        double front = -0.5, back = -0.3125;
        if (lower) {
            box(wood, -0.5, 0, front, 0.5, 1, back);
        } else {
            // верхняя половина с окном
            box(wood, -0.5, 0, front, -0.3125, 1, back);
            box(wood, 0.3125, 0, front, 0.5, 1, back);
            box(wood, -0.3125, 0, front, 0.3125, 0.1875, back);
            box(wood, -0.3125, 0.8125, front, 0.3125, 1, back);
            box(sprite("minecraft:blocks/glass"), -0.3125, 0.1875, -0.42, 0.3125, 0.8125, -0.39);
        }
        if (lower) { // ручки с обеих сторон у свободного края
            double hx = flip ? -0.38 : 0.28;
            box(metal, hx, 0.82, front - 0.06, hx + 0.1, 0.9, back + 0.06);
        }
    }

    /** Стеклянная створка в тонкой металлической раме уезжает вбок. */
    private void sliding(BlockPos pos, BlockPanel block, boolean flip, float p) {
        GlStateManager.translate((flip ? 0.875 : -0.875) * p, 0, 0);
        TextureAtlasSprite metal = sprite("minecraft:blocks/iron_block");
        boolean lower = getWorld().getBlockState(pos.up()).getBlock() == block;
        double z1 = -0.0625, z2 = 0.0625;

        box(metal, -0.5, 0, z1, -0.4375, 1, z2);
        box(metal, 0.4375, 0, z1, 0.5, 1, z2);
        if (lower) box(metal, -0.4375, 0, z1, 0.4375, 0.0625, z2);
        else box(metal, -0.4375, 0.9375, z1, 0.4375, 1, z2);
        box(sprite("minecraft:blocks/glass"), -0.4375, lower ? 0.0625 : 0, -0.015,
                0.4375, lower ? 1 : 0.9375, 0.015);

        if (lower) { // ручка у свободного края
            double hx = flip ? -0.4 : 0.34;
            box(metal, hx, 0.7, z1 - 0.04, hx + 0.06, 1, z2 + 0.04);
        }
    }

    private void garage(BlockPos pos, BlockPanel block, float p) {
        int below = 0, above = 0;
        while (below < 16 && getWorld().getBlockState(pos.down(below + 1)).getBlock() == block) below++;
        while (above < 16 && getWorld().getBlockState(pos.up(above + 1)).getBlock() == block) above++;
        double height = below + above + 1;
        TextureAtlasSprite metal = sprite("minecraft:blocks/iron_block");

        // четыре секции на блок едут вверх, а затем по потолку внутрь
        for (int i = 0; i < 4; i++) {
            double s = below + i * 0.25 + 0.125 + p * height;
            if (s <= height - 0.0625) {
                double sy = s - below;
                box(metal, -0.5, sy - 0.115, -0.0625, 0.5, sy + 0.115, 0.0625);
            } else {
                double depth = s - height;
                double top = height - below;
                box(metal, -0.5, top - 0.125, depth - 0.115, 0.5, top, depth + 0.115);
            }
        }
    }

    private static TextureAtlasSprite sprite(String name) {
        return Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(name);
    }

    private static void box(TextureAtlasSprite s, double x1, double y1, double z1, double x2, double y2, double z2) {
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder b = tess.getBuffer();
        b.begin(7, DefaultVertexFormats.POSITION_TEX_NORMAL);
        float u = (float) Math.min(16, (x2 - x1) * 16), v = (float) Math.min(16, (y2 - y1) * 16);
        float w = (float) Math.min(16, (z2 - z1) * 16);
        face(b, s, u, v, 0, 0, -1, x1, y2, z1, x2, y2, z1, x2, y1, z1, x1, y1, z1);
        face(b, s, u, v, 0, 0, 1, x2, y2, z2, x1, y2, z2, x1, y1, z2, x2, y1, z2);
        face(b, s, w, v, -1, 0, 0, x1, y2, z2, x1, y2, z1, x1, y1, z1, x1, y1, z2);
        face(b, s, w, v, 1, 0, 0, x2, y2, z1, x2, y2, z2, x2, y1, z2, x2, y1, z1);
        face(b, s, u, w, 0, 1, 0, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1);
        face(b, s, u, w, 0, -1, 0, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        tess.draw();
    }

    private static void face(BufferBuilder b, TextureAtlasSprite s, float u, float v, float nx, float ny, float nz,
                             double... c) {
        float[] us = {0, u, u, 0}, vs = {0, 0, v, v};
        for (int i = 0; i < 4; i++) {
            b.pos(c[i * 3], c[i * 3 + 1], c[i * 3 + 2])
                    .tex(s.getInterpolatedU(us[i]), s.getInterpolatedV(vs[i]))
                    .normal(nx, ny, nz).endVertex();
        }
    }
}
