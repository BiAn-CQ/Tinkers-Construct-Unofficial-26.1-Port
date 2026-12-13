package slimeknights.tconstruct.library.client.data.material;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import slimeknights.tconstruct.library.client.data.GenericTextureGenerator;
import slimeknights.tconstruct.library.client.data.spritetransformer.ISpriteTransformer;
import slimeknights.tconstruct.library.client.data.util.DataGenSpriteReader;
import slimeknights.tconstruct.library.materials.definition.MaterialId;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

/** Generator transforming the trim palette using our material generators */
public class TrimMaterialPaletteGenerator extends GenericTextureGenerator {
  private static final String PALETTE_TEXTURES = "textures/palettes";

  private final String name;
  private final MaterialId[] materials;
  private final AbstractMaterialSpriteProvider materialProvider;
  private final ResourceManager resourceManager;
  private final PackOutput.PathProvider trimMappings;
  public TrimMaterialPaletteGenerator(PackOutput packOutput, String name, ResourceManager resourceManager, AbstractMaterialSpriteProvider materialProvider, MaterialId... materials) {
    super(packOutput, PALETTE_TEXTURES);
    this.name = name;
    this.resourceManager = resourceManager;
    this.materialProvider = materialProvider;
    this.materials = materials;
    this.trimMappings = packOutput.createPathProvider(PackOutput.Target.RESOURCE_PACK, "maps/unchecked");
  }

  /** Gets the sprite transformer for the given material */
  protected ISpriteTransformer getTransformer(MaterialId material) {
    return Objects.requireNonNull(materialProvider.getMaterialInfo(material.location()), "Missing material provider " + material).getTransformer();
  }

  @SuppressWarnings("removal")
  @Override
  public CompletableFuture<?> run(CachedOutput cache) {
    DataGenSpriteReader spriteReader = new DataGenSpriteReader(resourceManager, PALETTE_TEXTURES);
    try {
      // create JSON of all materials for compat with trimmed
      JsonObject trimmedJson = new JsonObject();
      JsonObject values = new JsonObject();
      for (MaterialId material : materials) {
        values.addProperty(material.location().toString(), name + "_" + material.getSuffix());
      }
      trimmedJson.add("pairs", values);

      NativeImage original = spriteReader.read(Identifier.withDefaultNamespace("trim_base"));
      Identifier permutations = Identifier.fromNamespaceAndPath("trimmed", "custom_trim_material_permutations");
      return allOf(Stream.concat(
        Stream.of(DataProvider.saveStable(cache, trimmedJson, trimMappings.json(permutations))),
        Arrays.stream(materials).map(material -> saveImage(cache, material.location(), getTransformer(material).transformCopy(original, false)))))
        .thenRunAsync(spriteReader::closeAll);
    } catch (IOException ex) {
      return CompletableFuture.failedFuture(ex);
    }
  }

  @Override
  public String getName() {
    return name + " Material Trim Palette Generator";
  }
}
