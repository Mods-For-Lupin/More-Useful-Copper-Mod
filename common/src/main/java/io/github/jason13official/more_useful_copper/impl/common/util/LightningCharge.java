package io.github.jason13official.more_useful_copper.impl.common.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/// lightning `charged` state helper for copper armor and tools (our mod)
public final class LightningCharge {

  public static final String CHARGED_KEY = "charged";

  /// does `stack` have the `charged` tag?
  public static boolean isCharged(ItemStack stack) {
    CustomData data = stack.get(DataComponents.CUSTOM_DATA);
    return data != null && data.contains(CHARGED_KEY);
  }
}
