/*
 * Copyright (c) 2019-2026 GeyserMC. http://geysermc.org
 *
 *  Permission is hereby granted, free of charge, to any person obtaining a copy
 *  of this software and associated documentation files (the "Software"), to deal
 *  in the Software without restriction, including without limitation the rights
 *  to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 *  copies of the Software, and to permit persons to whom the Software is
 *  furnished to do so, subject to the following conditions:
 *
 *  The above copyright notice and this permission notice shall be included in
 *  all copies or substantial portions of the Software.
 *
 *  THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 *  IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 *  FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 *  AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 *  LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 *  OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN
 *  THE SOFTWARE.
 *
 *  @author GeyserMC
 *  @link https://github.com/GeyserMC/PackConverter
 *
 */

package org.geysermc.pack.converter.type.model;

import net.kyori.adventure.key.Key;
import org.geysermc.pack.bedrock.resource.BedrockResourcePack;
import org.geysermc.pack.bedrock.resource.models.entity.ModelEntity;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.Geometry;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.Bones;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.Description;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.ItemDisplayTransforms;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.Cubes;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.Uv;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.Down;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.East;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.North;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.South;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.Up;
import org.geysermc.pack.bedrock.resource.models.entity.modelentity.geometry.bones.cubes.uv.West;
import org.geysermc.pack.converter.pipeline.AssetCombiner;
import org.geysermc.pack.converter.pipeline.AssetConverter;
import org.geysermc.pack.converter.pipeline.AssetExtractor;
import org.geysermc.pack.converter.pipeline.CombineContext;
import org.geysermc.pack.converter.pipeline.ConversionContext;
import org.geysermc.pack.converter.pipeline.ExtractionContext;
import org.jetbrains.annotations.Nullable;
import team.unnamed.creative.ResourcePack;
import team.unnamed.creative.base.CubeFace;
import team.unnamed.creative.model.Element;
import team.unnamed.creative.model.ElementFace;
import team.unnamed.creative.model.ElementRotation;
import team.unnamed.creative.model.ItemTransform;
import team.unnamed.creative.model.Model;
import team.unnamed.creative.texture.TextureUV;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public record ModelConverter(boolean convertItemModels) implements AssetExtractor<Model>, AssetConverter<Model, BedrockModel>, AssetCombiner<BedrockModel> {
    public static final ModelConverter INSTANCE = new ModelConverter(false);

    private static final String FORMAT_VERSION = "1.26.40";
    private static final String GEOMETRY_FORMAT = "geometry.%s";

    private static final float[] ELEMENT_OFFSET = new float[] { 8, 0, 8 };

    @Override
    public Collection<Model> extract(ResourcePack pack, ExtractionContext context) {
        ModelStitcher.Provider modelProvider = context.vanillaPack()
                .map(vanilla -> ModelStitcher.vanillaProvider(pack, vanilla))
                .orElseGet(() -> ModelStitcher.baseProvider(pack));
        // TODO maybe parallel, if model stitching takes a lot of time
        return pack.models().stream()
                .map(model -> new ModelStitcher(modelProvider, model, context.logListener()).stitch())
                .toList();
    }

    @Override
    public BedrockModel convert(Model model, ConversionContext context) throws Exception {
        List<Element> elements = model.elements();
        if (elements.isEmpty()) {
            context.debug("Model " + model.key().key() + " has no elements");
            return null;
        }

        String value = model.key().value();
        context.debug("Converting model " + model.key().key() + ":" + value);

        // TODO: Convert item models but save differently?
        if (value.startsWith("item/") && !convertItemModels) {
            return null;
        }

        ModelEntity modelEntity = new ModelEntity();
        modelEntity.formatVersion(FORMAT_VERSION);

        Geometry geometry = new Geometry();

        String namespace = model.key().namespace();
        String fileName = value.substring(value.indexOf('/') + 1).replace('/', '.');

        String geoName = (namespace.equals(Key.MINECRAFT_NAMESPACE) ? "" : namespace + ".") + fileName;

        // TODO: Don't hardcode all this
        Description description = new Description();
        description.identifier(String.format(GEOMETRY_FORMAT, geoName));
        description.textureWidth(16);
        description.textureHeight(16);
        description.visibleBoundsWidth(2);
        description.visibleBoundsHeight(2);
        description.visibleBoundsOffset(new float[] { 0.0f, 0.25f, 0.0f });
        geometry.description(description);

        List<Bones> bones = new ArrayList<>();

        // TODO: Should each element be its own bone rather
        //       than its own cube in the same bone?
        int i = 0;
        for (Element element : elements) {
            float[] from = element.from().toArray();
            float[] to = element.to().toArray();

            Bones bone = new Bones();
            bone.name("bone_" + i++);
            bone.pivot(new float[] { ELEMENT_OFFSET[0], ELEMENT_OFFSET[1], -ELEMENT_OFFSET[2] });

            Cubes cube = new Cubes();
            cube.origin(new float[] { ELEMENT_OFFSET[0] - to[0], from[1], from[2] - ELEMENT_OFFSET[2] });
            cube.size(new float[] { to[0] - from[0], to[1] - from[1], to[2] - from[2] });

            ElementRotation elementRotation = element.rotation();
            if (elementRotation != null) {
                float[] origin = elementRotation.origin().toArray();
                cube.pivot(new float[] { ELEMENT_OFFSET[0] - origin[0], origin[1] - ELEMENT_OFFSET[1], origin[2] - ELEMENT_OFFSET[2] });

                // Bedrock rotates the other way to Java, except on Z where negating the X coordinates above cancels it out
                float angle = elementRotation.angle();
                float[] rotation = new float[3];
                switch (elementRotation.axis()) {
                    case X -> rotation[0] = -angle;
                    case Y -> rotation[1] = -angle;
                    case Z -> rotation[2] = angle;
                }

                cube.rotation(rotation);
            }

            Uv uv = new Uv();
            for (Map.Entry<CubeFace, ElementFace> entry : element.faces().entrySet()) {
                CubeFace face = entry.getKey();
                ElementFace elementFace = entry.getValue();
                if (elementFace.uv() == null) {
                    continue;
                }

                // The Java pack lib we use does this weird thing where it
                // divides the UV by 16, so we need to multiply it by 16

                String texture = elementFace.texture().replace("#", "");
                applyUv(uv, face, texture, multiplyUv(elementFace.uv(), 16f), elementFace.rotation());
            }

            cube.uv(uv);
            bone.cubes(List.of(cube));

            bones.add(bone);
        }

        geometry.bones(bones);

        // Bedrock applies these the same way Java does, so we can just copy them over
        for (Map.Entry<ItemTransform.Type, ItemTransform> entry : model.display().entrySet()) {
            // Bedrock's own shelf placement already matches Java's
            if (entry.getKey() == ItemTransform.Type.ON_SHELF) continue;

            ItemDisplayTransforms transform = new ItemDisplayTransforms();
            transform.rotation(entry.getValue().rotation().toArray());
            transform.translation(entry.getValue().translation().toArray());
            transform.scale(entry.getValue().scale().toArray());
            geometry.itemDisplayTransforms().put(entry.getKey().name().toLowerCase(Locale.ROOT), transform);
        }

        modelEntity.geometry(List.of(geometry));

        if (model.key().namespace().contains("entity")) {
            return new BedrockModel(BedrockModel.ModelType.ENTITY, fileName + ".json", modelEntity);
        } else {
            // Bedrock only has a concept of entity or block models
            return new BedrockModel(BedrockModel.ModelType.BLOCK, fileName + ".json", modelEntity);
        }
    }

    @Override
    public void include(BedrockResourcePack pack, List<BedrockModel> bedrockModels, CombineContext context) {
        List<String> entityModels = new ArrayList<>();
        List<String> blockModels = new ArrayList<>();

        for (BedrockModel model : bedrockModels) {
            switch (model.type()) {
                case ENTITY -> {
                    if (entityModels.contains(model.fileName())) {
                        context.warn("Conflicting entity model " + model.fileName() + "!");
                        continue;
                    }
                    entityModels.add(model.fileName());
                    pack.addEntityModel(model.model(), model.fileName());
                }
                case BLOCK -> {
                    if (blockModels.contains(model.fileName())) {
                        context.warn("Conflicting entity model " + model.fileName() + "!");
                        continue;
                    }
                    blockModels.add(model.fileName());
                    pack.addBlockModel(model.model(), model.fileName());
                }
            }
        }
    }

    private TextureUV multiplyUv(TextureUV textureUV, float mult) {
        return TextureUV.uv(textureUV.from().multiply(mult), textureUV.to().multiply(mult));
    }

    private static void applyUv(Uv uv, CubeFace face, String texture, TextureUV faceUv, int rotation) {
        float[] uvs;
        float[] uvSize;

        // These values are flipped for some reason
        if (face == CubeFace.DOWN || face == CubeFace.UP) {
            uvs = new float[] { faceUv.to().x(), faceUv.to().y() };
            uvSize = new float[] { faceUv.from().x() - faceUv.to().x(), faceUv.from().y() - faceUv.to().y() };
        } else {
            uvs = new float[] { faceUv.from().x(), faceUv.from().y() };
            uvSize = new float[] { faceUv.to().x() - faceUv.from().x(), faceUv.to().y() - faceUv.from().y() };
        }

        // Java and Bedrock both rotate the texture clockwise in 90 degree steps
        Integer uvRotation = Math.floorMod(rotation, 360) == 0 ? null : Math.floorMod(rotation, 360);
        applyUvFace(uv, face, uvs, uvSize, texture, uvRotation);
    }

    private static void applyUvFace(Uv uv, CubeFace face, float[] start, float[] size, @Nullable String material, @Nullable Integer rotation) {
        switch (face) {
            case NORTH -> {
                North north = new North();
                north.uv(start);
                north.uvSize(size);
                north.materialInstance(material);
                if (rotation != null) north.uvRotation(rotation);
                uv.north(north);
            }
            case SOUTH -> {
                South south = new South();
                south.uv(start);
                south.uvSize(size);
                south.materialInstance(material);
                if (rotation != null) south.uvRotation(rotation);
                uv.south(south);
            }
            case EAST -> {
                East east = new East();
                east.uv(start);
                east.uvSize(size);
                east.materialInstance(material);
                if (rotation != null) east.uvRotation(rotation);
                uv.east(east);
            }
            case WEST -> {
                West west = new West();
                west.uv(start);
                west.uvSize(size);
                west.materialInstance(material);
                if (rotation != null) west.uvRotation(rotation);
                uv.west(west);
            }
            case UP -> {
                Up up = new Up();
                up.uv(start);
                up.uvSize(size);
                up.materialInstance(material);
                if (rotation != null) up.uvRotation(rotation);
                uv.up(up);
            }
            case DOWN -> {
                Down down = new Down();
                down.uv(start);
                down.uvSize(size);
                down.materialInstance(material);
                if (rotation != null) down.uvRotation(rotation);
                uv.down(down);
            }
        }
    }
}
