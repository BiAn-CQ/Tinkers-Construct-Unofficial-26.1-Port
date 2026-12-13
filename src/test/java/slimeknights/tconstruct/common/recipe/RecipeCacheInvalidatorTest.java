package slimeknights.tconstruct.common.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.server.ReloadableServerResources;
import net.minecraft.server.ServerFunctionLibrary;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.TConstruct;

import java.util.HashMap;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RecipeCacheInvalidatorTest {
  @Test
  void cacheInvalidatorRunsBeforeFunctionReload() {
    ServerFunctionLibrary functions = mock(ServerFunctionLibrary.class);
    ReloadableServerResources resources = mock(ReloadableServerResources.class);
    when(resources.listeners()).thenReturn(List.of(functions));
    AddServerReloadListenersEvent event = new AddServerReloadListenersEvent(resources, new HashMap<>());

    RecipeCacheInvalidator.onReloadListenerReload(event);

    var invalidator = event.getRegistry().get(TConstruct.getResource("recipe_cache"));
    assertThat(invalidator).isNotNull();
    assertThat(event.getGraph().hasEdgeConnecting(invalidator, functions)).isTrue();
  }
}
