package slimeknights.tconstruct.fluids.fluids;

import slimeknights.mantle.fluid.MantleFlowingFluid;
import slimeknights.mantle.registration.FluidBuilder;

/** Flowing slime fluid with the movement and block effects configured by its registration. */
public class SlimeFluid extends MantleFlowingFluid {
  public SlimeFluid(FluidBuilder<?> builder) {
    super(builder);
  }
}
