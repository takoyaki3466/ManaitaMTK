package com.takoy3466.manaitamtk.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

/**
 * 虹色の雷の形と色。幹となる折れ線と数本の枝を、芯・光・にじみの3層で重ねます。
 * 色は高さと時間で虹色に流れます。
 */
@OnlyIn(Dist.CLIENT)
public final class MTKBoltGeometry {
    private static final int SEGMENTS = 18;
    private static final float HEIGHT = 128f;

    /** 層ごとの 太さ, 彩度, 不透明度 */
    private static final float[][] LAYERS = {
            {0.07f, 0.15f, 0.95f},
            {0.24f, 0.85f, 0.60f},
            {0.60f, 1.00f, 0.25f},
    };

    private MTKBoltGeometry() {
    }

    /**
     * @param time 色を流すための時間(秒)
     */
    public static void draw(VertexConsumer consumer, Matrix4f matrix, long seed, float time) {
        RandomSource random = RandomSource.create(seed);
        float hueOffset = random.nextFloat();

        float[] xs = new float[SEGMENTS + 1];
        float[] zs = new float[SEGMENTS + 1];
        for (int i = 1; i <= SEGMENTS; i++) {
            xs[i] = xs[i - 1] + (random.nextFloat() - 0.5f) * 3.4f;
            zs[i] = zs[i - 1] + (random.nextFloat() - 0.5f) * 3.4f;
        }
        float segmentHeight = HEIGHT / SEGMENTS;

        for (float[] layer : LAYERS) {
            for (int i = 0; i < SEGMENTS; i++) {
                float hue = hueOffset + (float) i / SEGMENTS * 0.9f + time * 0.6f;
                segment(consumer, matrix,
                        xs[i], i * segmentHeight, zs[i],
                        xs[i + 1], (i + 1) * segmentHeight, zs[i + 1],
                        layer[0], hue, layer[1], layer[2]);
            }
        }

        int branches = 3 + random.nextInt(4);
        for (int b = 0; b < branches; b++) {
            int start = 3 + random.nextInt(SEGMENTS - 4);
            float x = xs[start];
            float y = start * segmentHeight;
            float z = zs[start];
            float dirX = (random.nextFloat() - 0.5f) * 4f;
            float dirZ = (random.nextFloat() - 0.5f) * 4f;
            int length = 3 + random.nextInt(4);
            for (int i = 0; i < length; i++) {
                float nx = x + dirX + (random.nextFloat() - 0.5f) * 2f;
                float ny = y - segmentHeight * (0.6f + random.nextFloat() * 0.5f);
                float nz = z + dirZ + (random.nextFloat() - 0.5f) * 2f;
                float hue = hueOffset + (float) (start - i) / SEGMENTS * 0.9f + time * 0.6f;
                for (float[] layer : LAYERS) {
                    segment(consumer, matrix, x, y, z, nx, ny, nz, layer[0] * 0.55f, hue, layer[1], layer[2] * 0.8f);
                }
                x = nx;
                y = ny;
                z = nz;
            }
        }
    }

    private static void segment(VertexConsumer c, Matrix4f m,
                                float x0, float y0, float z0, float x1, float y1, float z1,
                                float width, float hue, float saturation, float alpha) {
        int rgb = Mth.hsvToRgb(hue - Mth.floor(hue), saturation, 1.0f);
        float r = (rgb >> 16 & 0xFF) / 255f;
        float g = (rgb >> 8 & 0xFF) / 255f;
        float b = (rgb & 0xFF) / 255f;
        quad(c, m, x0 - width, y0, z0, x1 - width, y1, z1, x1 + width, y1, z1, x0 + width, y0, z0, r, g, b, alpha);
        quad(c, m, x0, y0, z0 - width, x1, y1, z1 - width, x1, y1, z1 + width, x0, y0, z0 + width, r, g, b, alpha);
    }

    private static void quad(VertexConsumer c, Matrix4f m,
                             float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz,
                             float r, float g, float b, float a) {
        c.vertex(m, ax, ay, az).color(r, g, b, a).endVertex();
        c.vertex(m, bx, by, bz).color(r, g, b, a).endVertex();
        c.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
        c.vertex(m, dx, dy, dz).color(r, g, b, a).endVertex();
        c.vertex(m, dx, dy, dz).color(r, g, b, a).endVertex();
        c.vertex(m, cx, cy, cz).color(r, g, b, a).endVertex();
        c.vertex(m, bx, by, bz).color(r, g, b, a).endVertex();
        c.vertex(m, ax, ay, az).color(r, g, b, a).endVertex();
    }
}
