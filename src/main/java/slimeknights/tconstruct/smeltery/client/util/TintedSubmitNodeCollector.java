package slimeknights.tconstruct.smeltery.client.util;

import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.resources.Identifier;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.BakedQuad.MaterialInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Quaternionf;

/** Applies the casting fade/heat color to deferred 26.1 render submissions. */
public class TintedSubmitNodeCollector implements SubmitNodeCollector {
  private final SubmitNodeCollector delegate;
  private final int tintColor;
  private final int red;
  private final int green;
  private final int blue;
  private final int alpha;

  public TintedSubmitNodeCollector(SubmitNodeCollector delegate, int alpha, int temperature) {
    this.delegate = delegate;
    this.alpha = Math.clamp(alpha, 0, 0xFF);
    temperature = Math.clamp(temperature, 0, 0xFF);
    this.red = 0xFF - temperature * (0xFF - 0xB0) / 0xFF;
    this.green = 0xFF - temperature * (0xFF - 0x60) / 0xFF;
    this.blue = 0xFF - temperature * (0xFF - 0x20) / 0xFF;
    this.tintColor = ARGB.color(this.alpha, this.red, this.green, this.blue);
  }

  @Override
  public OrderedSubmitNodeCollector order(int order) {
    return delegate.order(order);
  }

  @Override
  public void submitShadow(PoseStack pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
    delegate.submitShadow(pose, radius, pieces);
  }

  @Override
  public void submitNameTag(PoseStack pose, Vec3 offset, int yOffset, Component text, boolean seeThrough,
                            int light, CameraRenderState camera) {
    delegate.submitNameTag(pose, offset, yOffset, text, seeThrough, light, camera);
  }

  @Override
  public void submitText(PoseStack pose, float x, float y, FormattedCharSequence text, boolean dropShadow,
                         Font.DisplayMode mode, int light, int color, int backgroundColor, int outlineColor) {
    delegate.submitText(pose, x, y, text, dropShadow, mode, light, ARGB.multiply(color, tintColor), backgroundColor, outlineColor);
  }

  @Override
  public void submitTextBackground(PoseStack pose, float x0, float y0, float x1, float y1, int color,
                                   Font.DisplayMode mode, int light) {
    delegate.submitTextBackground(pose, x0, y0, x1, y1, ARGB.multiply(color, tintColor), mode, light);
  }

  @Override
  public void submitFlame(PoseStack pose, EntityRenderState state, Quaternionf rotation) {
    delegate.submitFlame(pose, state, rotation);
  }

  @Override
  public void submitLeash(PoseStack pose, EntityRenderState.LeashState state) {
    delegate.submitLeash(pose, state);
  }

  @Override
  public <S> void submitModel(Model<? super S> model, S state, PoseStack pose, RenderType renderType, int light,
                              int overlay, int color, UvMapping uvMapping, int outlineColor) {
    delegate.submitModel(model, state, pose, renderType, light, overlay, ARGB.multiply(color, tintColor), uvMapping, outlineColor);
  }

  @Override
  public <S> void submitCrumblingOverlay(Model<? super S> model, S state, PoseStack pose, RenderType renderType,
                                         int light, int overlay, int color, ModelFeatureRenderer.CrumblingOverlay crumbling) {
    delegate.submitCrumblingOverlay(model, state, pose, renderType, light, overlay, ARGB.multiply(color, tintColor), crumbling);
  }

  @Override
  public void submitMovingBlock(PoseStack pose, MovingBlockRenderState state, int outlineColor) {
    delegate.submitMovingBlock(pose, state, outlineColor);
  }

  @Override
  public void submitBlockModel(PoseStack pose, RenderType renderType, List<BlockStateModelPart> parts, int[] tints,
                               int light, int overlay, int outlineColor) {
    int[] colors = tints.clone();
    for (int i = 0; i < colors.length; i++) {
      colors[i] = ARGB.multiply(colors[i], tintColor);
    }
    delegate.submitBlockModel(pose, renderType, parts, colors, light, overlay, outlineColor);
  }

  @Override
  public void submitBreakingBlockModel(PoseStack pose, List<BlockStateModelPart> parts, int progress, boolean translucent) {
    delegate.submitBreakingBlockModel(pose, parts, progress, translucent);
  }

  @Override
  public void submitShapeOutline(PoseStack pose, VoxelShape shape, RenderType renderType, int color, float width, boolean afterTerrain) {
    delegate.submitShapeOutline(pose, shape, renderType, ARGB.multiply(color, tintColor), width, afterTerrain);
  }

  @Override
  public void submitItem(PoseStack pose, ItemDisplayContext displayContext, int light, int overlay, int outlineColor,
                         int[] tints, ItemQuads source, ItemStackRenderState.FoilType foilType) {
    List<BakedQuad> quads = source.all();
    int[] colors = new int[quads.size()];
    List<BakedQuad> tintedQuads = new ArrayList<>(quads.size());
    for (int i = 0; i < quads.size(); i++) {
      BakedQuad quad = quads.get(i);
      MaterialInfo material = quad.materialInfo();
      int baseColor = material.isTinted() && material.tintIndex() >= 0 && material.tintIndex() < tints.length
        ? tints[material.tintIndex()] : -1;
      colors[i] = ARGB.multiply(baseColor, tintColor);
      Identifier atlas = material.sprite().atlasLocation();
      RenderType renderType = alpha < 0xFF ? RenderTypes.itemTranslucent(atlas) : material.itemRenderType();
      RenderType glint = alpha < 0xFF ? RenderTypes.itemTranslucentGlint(atlas) : material.itemGlintRenderType();
      RenderType specialGlint = alpha < 0xFF ? RenderTypes.itemTranslucentGlintSpecial(atlas) : material.itemGlintSpecialRenderType();
      MaterialInfo tintedMaterial = new MaterialInfo(material.sprite(), material.layer(), renderType, glint, specialGlint, i,
        material.shadeDirectionOverride(), material.lightEmission(), material.ambientOcclusion());
      tintedQuads.add(new BakedQuad(quad.position0(), quad.position1(), quad.position2(), quad.position3(),
                                    quad.packedUV0(), quad.packedUV1(), quad.packedUV2(), quad.packedUV3(),
                                    quad.direction(), tintedMaterial));
    }
    delegate.submitItem(pose, displayContext, light, overlay, outlineColor, colors, ItemQuads.split(tintedQuads), foilType);
  }

  @Override
  public void submitCustomGeometry(PoseStack pose, RenderType renderType, SubmitNodeCollector.CustomGeometryRenderer renderer) {
    delegate.submitCustomGeometry(pose, renderType,
      (immutablePose, buffer) -> renderer.render(immutablePose, new TintedVertexBuilder(buffer, red, green, blue, alpha)));
  }

  @Override
  public void submitQuadParticleGroup(QuadParticleRenderState particles) {
    delegate.submitQuadParticleGroup(particles);
  }

  @Override
  public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState camera, boolean onTop) {
    delegate.submitGizmoPrimitives(group, camera, onTop);
  }
}
