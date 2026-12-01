package com.takoy3466.manaitamtk.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.takoy3466.manaitamtk.client.MTKBoltCompositor;
import com.takoy3466.manaitamtk.client.MTKBoltGeometry;
import com.takoy3466.manaitamtk.entity.MTKRainbowLightning;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class MTKRainbowLightningRenderer extends EntityRenderer<MTKRainbowLightning> {

    public MTKRainbowLightningRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(MTKRainbowLightning bolt, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffers, int packedLight) {
        Matrix4f matrix = poseStack.last().pose();
        // 時間停止の演出中は、白黒処理の影響を受けない別の描画先へ回す
        if (MTKBoltCompositor.queue(matrix, bolt.seed)) {
            return;
        }
        MTKBoltGeometry.draw(buffers.getBuffer(RenderType.lightning()), matrix, bolt.seed, MTKBoltCompositor.colorTime());
    }

    @Override
    public ResourceLocation getTextureLocation(MTKRainbowLightning bolt) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
