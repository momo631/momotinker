package com.momosensei.momotinker.Items.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IGeometryLoader;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;
import org.joml.Vector3f;
import slimeknights.tconstruct.library.client.model.tools.ToolModel;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;

public record OverlayToolModel(ToolModel tool, ResourceLocation stateModel, List<String> path,
                               List<Slot> slots) implements IUnbakedGeometry<OverlayToolModel> {
  record Slot(ResourceLocation model, IQuadTransformer transform) {
  }
  public static final IGeometryLoader<OverlayToolModel> LOADER = (json, context) -> {
    JsonObject cfg = json.getAsJsonObject("counted_overlay");
    List<String> path = new ArrayList<>();
    cfg.getAsJsonArray("nbt_path").forEach(key -> path.add(key.getAsString()));
    if (path.isEmpty()) throw new JsonParseException("counted_overlay.nbt_path cannot be empty");
    List<Slot> slots = new ArrayList<>();
    for (JsonElement element : cfg.getAsJsonArray("slots")) {
      JsonObject slot = element.getAsJsonObject();
      JsonArray pos = slot.getAsJsonArray("offset");
      JsonArray scale = slot.getAsJsonArray("scale");
      Vector3f factors = new Vector3f(scale.get(0).getAsFloat(), scale.get(1).getAsFloat(), scale.get(2).getAsFloat());
      Vector3f translation = new Vector3f(pos.get(0).getAsFloat(), pos.get(1).getAsFloat(), pos.get(2).getAsFloat()).div(16);

      translation.sub(0.5f, 0.5f, 0.5f).mul(factors).add(0.5f, 0.5f, 0.5f);
      slots.add(new Slot(new ResourceLocation(slot.get("model").getAsString()), QuadTransformers.applying(
              new Transformation(translation, null, factors, null))));
    }
    return new OverlayToolModel(ToolModel.deserialize(json, context),
            new ResourceLocation(json.get("state_model").getAsString()), List.copyOf(path), List.copyOf(slots));
  };

  @Override
  public void resolveParents(Function<ResourceLocation, UnbakedModel> models, IGeometryBakingContext ctx) {
    models.apply(stateModel).resolveParents(models);
    slots.stream().map(Slot::model).distinct().forEach(id -> models.apply(id).resolveParents(models));
  }

  private int count(ItemStack stack) {
    Tag value = stack.getTag();
    for (String key : path) {
      if (!(value instanceof CompoundTag compound)) return 0;
      value = compound.get(key);
    }
    return value instanceof NumericTag number ? (int) Math.min(slots.size(), Math.max(0L, number.getAsLong())) : 0;
  }

  @Override
  public BakedModel bake(IGeometryBakingContext owner, ModelBaker baker, Function<Material, TextureAtlasSprite> sprites, ModelState state, ItemOverrides unused, ResourceLocation location) {
    BakedModel plain = Objects.requireNonNull(baker.bake(stateModel, state));
    Map<ResourceLocation, BakedModel> models = new HashMap<>();
    for (Slot slot : slots) models.computeIfAbsent(slot.model, id -> Objects.requireNonNull(baker.bake(id, state)));
    ItemOverrides additive = new ItemOverrides() {
      @Override
      public BakedModel resolve(BakedModel original, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        Function<BakedModel, BakedModel> resolve = model -> Objects.requireNonNullElse(
                model.getOverrides().resolve(model, stack, level, entity, seed), model);
        BakedModel base = resolve.apply(plain);
        int n = count(stack);
        List<Layer> layers = new ArrayList<>(n);
        Map<BakedModel, BakedModel> resolved = new IdentityHashMap<>();
        for (int i = 0; i < n; i++) {
          Slot slot = slots.get(i);
          layers.add(new Layer(resolved.computeIfAbsent(models.get(slot.model), resolve), slot.transform));
        }
        return new Layers(base, layers);
      }
    };
    return tool.bake(owner, baker, sprites, state, additive, location);
  }

  private record Layer(BakedModel model, IQuadTransformer transform) {
  }

  private static final class Layers extends BakedModelWrapper<BakedModel> {
    private final List<Layer> layers;

    Layers(BakedModel base, List<Layer> layers) {
      super(base);
      this.layers = layers;
    }

    @Override
    public ItemOverrides getOverrides() {
      return ItemOverrides.EMPTY;
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack pose, boolean left) {
      List<Layer> selected = new ArrayList<>(layers.size());
      for (Layer layer : layers)
        selected.add(new Layer(layer.model.applyTransform(ctx, new PoseStack(), left), layer.transform));
      return new Layers(originalModel.applyTransform(ctx, pose, left), selected);
    }

    @Override
    public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
      List<BakedModel> passes = new ArrayList<>(originalModel.getRenderPasses(stack, fabulous));
      for (Layer layer : layers)
        for (BakedModel pass : layer.model.getRenderPasses(stack, fabulous)) {
          passes.add(new PlacedPass(pass, layer.transform));
        }
      return passes;
    }
  }

  private static final class PlacedPass extends BakedModelWrapper<BakedModel> {
    private final IQuadTransformer transform;

    PlacedPass(BakedModel pass, IQuadTransformer transform) {
      super(pass);
      this.transform = transform;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState s, @Nullable Direction side, RandomSource rand) {
      return transform.process(originalModel.getQuads(s, side, rand));
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState s, @Nullable Direction side, RandomSource rand,
                                    ModelData data, @Nullable RenderType type) {
      return transform.process(originalModel.getQuads(s, side, rand, data, type));
    }
  }
}
