package com.ruslan.glitch.client;

import com.ruslan.glitch.GlitchMod;
import com.ruslan.glitch.entity.GlitchCrawlerEntity;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SpiderEntityModel;

/** Паук на длинных ногах с коленом и вертикальной "антенной". Анимация ног та же, что у обычного паука. */
public class GlitchCrawlerModel extends SpiderEntityModel<GlitchCrawlerEntity> {
    public static final EntityModelLayer LAYER = new EntityModelLayer(GlitchMod.id("glitch_crawler"), "main");

    public GlitchCrawlerModel(ModelPart root) {
        super(root);
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        root.addChild("head", ModelPartBuilder.create().uv(32, 4).cuboid(-3.0f, -3.0f, -3.0f, 6.0f, 6.0f, 6.0f),
                ModelTransform.pivot(0.0f, 2.0f, -3.0f));
        ModelPartData body0 = root.addChild("body0", ModelPartBuilder.create().uv(0, 0).cuboid(-3.0f, -3.0f, -3.0f, 6.0f, 6.0f, 6.0f),
                ModelTransform.pivot(0.0f, 2.0f, 0.0f));
        body0.addChild("antenna", ModelPartBuilder.create().uv(24, 0).cuboid(-1.0f, -16.0f, -1.0f, 2.0f, 16.0f, 2.0f),
                ModelTransform.pivot(0.0f, -3.0f, 0.0f));
        root.addChild("body1", ModelPartBuilder.create().uv(0, 12).cuboid(-5.0f, -4.0f, -6.0f, 10.0f, 8.0f, 12.0f),
                ModelTransform.pivot(0.0f, 2.0f, 9.0f));

        String[] names = {"right_hind_leg", "left_hind_leg", "right_middle_hind_leg", "left_middle_hind_leg",
                "right_middle_front_leg", "left_middle_front_leg", "right_front_leg", "left_front_leg"};
        float[] zs = {2f, 2f, 1f, 1f, 0f, 0f, -1f, -1f};
        for (int i = 0; i < names.length; i++) {
            boolean right = i % 2 == 0;
            ModelPartBuilder upper = right
                    ? ModelPartBuilder.create().uv(18, 0).cuboid(-15.0f, -1.0f, -1.0f, 16.0f, 2.0f, 2.0f)
                    : ModelPartBuilder.create().uv(18, 0).cuboid(-1.0f, -1.0f, -1.0f, 16.0f, 2.0f, 2.0f);
            ModelPartData leg = root.addChild(names[i], upper, ModelTransform.pivot(right ? -4.0f : 4.0f, 2.0f, zs[i]));
            leg.addChild("lower", ModelPartBuilder.create().uv(18, 6).cuboid(-1.0f, -1.0f, -1.0f, 2.0f, 16.0f, 2.0f),
                    ModelTransform.pivot(right ? -15.0f : 15.0f, 0.0f, 0.0f));
        }
        return TexturedModelData.of(data, 64, 64);
    }
}
