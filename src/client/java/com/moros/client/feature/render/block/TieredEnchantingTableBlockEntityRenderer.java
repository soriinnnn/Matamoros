package com.moros.client.feature.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.moros.feature.workstation.enchanting.block.entity.TieredEnchantingTableBlockEntity;
import net.minecraft.client.model.BookModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.EnchantTableRenderer;
import net.minecraft.client.resources.model.Material;
import net.minecraft.util.Mth;

public class TieredEnchantingTableBlockEntityRenderer implements BlockEntityRenderer<TieredEnchantingTableBlockEntity> {
    public static final Material BOOK_LOCATION = EnchantTableRenderer.BOOK_LOCATION;
    private final BookModel bookModel;

    public TieredEnchantingTableBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.bookModel = new BookModel(context.bakeLayer(ModelLayers.BOOK));
    }

    @Override
    public void render(TieredEnchantingTableBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.75F, 0.5F);
        float time = (float) blockEntity.time + partialTick;
        poseStack.translate(0.0F, 0.1F + Mth.sin(time * 0.1F) * 0.01F, 0.0F);

        float rotDiff = blockEntity.rot - blockEntity.oRot;
        while (rotDiff >= (float) Math.PI) {
            rotDiff -= (float) Math.PI * 2;
        }
        while (rotDiff < -(float) Math.PI) {
            rotDiff += (float) Math.PI * 2;
        }
        float rot = blockEntity.oRot + rotDiff * partialTick;
        poseStack.mulPose(Axis.YP.rotation(-rot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(80.0F));

        float flip = Mth.lerp(partialTick, blockEntity.oFlip, blockEntity.flip);
        float pageA = Mth.clamp(Mth.frac(flip + 0.25F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float pageB = Mth.clamp(Mth.frac(flip + 0.75F) * 1.6F - 0.3F, 0.0F, 1.0F);
        float open = Mth.lerp(partialTick, blockEntity.oOpen, blockEntity.open);
        this.bookModel.setupAnim(time, pageA, pageB, open);

        VertexConsumer consumer = BOOK_LOCATION.buffer(bufferSource, RenderType::entitySolid);
        this.bookModel.render(poseStack, consumer, packedLight, packedOverlay, -1);
        poseStack.popPose();
    }
}
