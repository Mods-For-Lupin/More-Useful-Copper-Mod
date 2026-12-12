package io.github.jason13official.more_useful_copper.impl.common.item.tool;

import io.github.jason13official.more_useful_copper.impl.common.ModConfig;
import io.github.jason13official.more_useful_copper.impl.common.util.LightningCharge;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

public class LightningAxeItem extends AxeItem {

  public LightningAxeItem(Tier tier, Properties properties) {
    super(tier, properties);
  }

  @Override
  public boolean isEnabled(FeatureFlagSet enabledFeatures) {
    return ModConfig.isVanillaBackportItemEnabled() && super.isEnabled(enabledFeatures);
  }

  @Override
  public boolean isFoil(ItemStack stack) {
    return LightningCharge.isCharged(stack) || super.isFoil(stack);
  }

  @Override
  public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    if (ModConfig.get().lightningEffectsEnabled && LightningCharge.isCharged(stack)) {
      float g = 2.0f;
      target.knockback(g, Mth.sin(attacker.getYRot() * (float) (Math.PI / 180.0)), -Mth.cos(attacker.getYRot() * (float) (Math.PI / 180.0)));
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LightningCharge.CHARGED_KEY));
    }
    return super.hurtEnemy(stack, target, attacker);
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
    if (LightningCharge.isCharged(stack)) {
      tooltipComponents.add(Component.literal("Imbued with knockback from lightning..."));
    }
    super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
  }
}
