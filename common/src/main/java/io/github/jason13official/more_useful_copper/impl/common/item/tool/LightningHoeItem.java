package io.github.jason13official.more_useful_copper.impl.common.item.tool;

import io.github.jason13official.more_useful_copper.impl.common.ModConfig;
import io.github.jason13official.more_useful_copper.impl.common.registry.ModItems;
import io.github.jason13official.more_useful_copper.impl.common.util.LightningCharge;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class LightningHoeItem extends HoeItem {

  public LightningHoeItem(Tier tier, Properties properties) {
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
  public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
    ItemStack stack = player.getItemInHand(usedHand);
    if (ModConfig.get().lightningEffectsEnabled && LightningCharge.isCharged(stack)) {
      if (level.getRandom().nextFloat() >= 0.5f && player.getHealth() < player.getMaxHealth()) {
        BlockPos pos = player.blockPosition().above();
        level.addParticle(ParticleTypes.HAPPY_VILLAGER, pos.getX(), pos.getY(), pos.getZ(), 0, 0.2, 0);
        player.heal(2.0f);
        player.getCooldowns().addCooldown(ModItems.COPPER_HOE, 40);
        // only spend the charge when the heal actually happens
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LightningCharge.CHARGED_KEY));
      }
    }
    return super.use(level, player, usedHand);
  }

  @Override
  public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
    if (LightningCharge.isCharged(stack)) {
      tooltipComponents.add(Component.literal("Holds a healing effect powered by lightning..."));
    }
    super.appendHoverText(stack, context, tooltipComponents, isAdvanced);
  }
}
