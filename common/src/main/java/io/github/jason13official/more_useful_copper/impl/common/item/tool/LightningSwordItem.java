package io.github.jason13official.more_useful_copper.impl.common.item.tool;

import io.github.jason13official.more_useful_copper.impl.common.ModConfig;
import io.github.jason13official.more_useful_copper.impl.common.util.LightningCharge;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class LightningSwordItem extends SwordItem {

  public LightningSwordItem(Tier tier, Properties properties) {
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
      Level level = target.level();
      LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
      if (bolt != null && level instanceof ServerLevel serverLevel) {
        bolt.moveTo(target.position());
        serverLevel.addFreshEntity(bolt);
      }
      CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LightningCharge.CHARGED_KEY));
    }
    return super.hurtEnemy(stack, target, attacker);
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
    if (LightningCharge.isCharged(stack)) {
      tooltipComponents.add(Component.literal("The residual lightning charge attracts more lightning..."));
    }
    super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
  }
}
