package io.github.jason13official.more_useful_copper.impl.common.item;

import io.github.jason13official.more_useful_copper.impl.common.ModConfig;
import io.github.jason13official.more_useful_copper.impl.common.registry.ModItems;
import io.github.jason13official.more_useful_copper.impl.common.util.LightningCharge;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

public class LightningArmorItem extends ArmorItem {

  private static final int EFFECT_DURATION = 200;

  public LightningArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
    super(material, type, properties);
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
  public boolean isEnchantable(ItemStack stack) {
    return super.isEnchantable(stack);
  }

  @Override
  public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {

    if (!ModConfig.get().lightningEffectsEnabled) {
      return;
    }

    if (!LightningCharge.isCharged(stack)) {
      return;
    }

    if (level.isClientSide()) {
      return;
    }

    if (!(entity instanceof LivingEntity living)) {
      return;
    }

    // inventoryTick runs for every inventory slot; only act on the piece actually worn
    if (living.getItemBySlot(getType().getSlot()) != stack) {
      return;
    }

    switch (getType()) {
      case HELMET ->
          living.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, EFFECT_DURATION, 0, false, false));
      case CHESTPLATE ->
          living.addEffect(new MobEffectInstance(MobEffects.REGENERATION, EFFECT_DURATION, 0, false, false));
      case LEGGINGS ->
          living.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, EFFECT_DURATION, 1, false, false));
      case BOOTS -> {
        living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EFFECT_DURATION, 0, false, false));
        if (allArmor(living)) {
          living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, EFFECT_DURATION, 1, false, false));
          living.addEffect(new MobEffectInstance(MobEffects.JUMP, EFFECT_DURATION, 0, false, false));
          living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, EFFECT_DURATION, 1, false, false));
        }
      }
      default -> {
        return;
      }
    }

    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(LightningCharge.CHARGED_KEY));
  }

  private boolean allArmor(LivingEntity living) {

    AtomicBoolean foundHelmet = new AtomicBoolean(false);
    AtomicBoolean foundChestplate = new AtomicBoolean(false);
    AtomicBoolean foundLeggings = new AtomicBoolean(false);
    AtomicBoolean foundBoots = new AtomicBoolean(false);

    living.getArmorSlots().forEach(stack -> {
      if (stack.is(ModItems.COPPER_HELMET)) {
        foundHelmet.set(true);
      }
      else if (stack.is(ModItems.COPPER_CHESTPLATE)) {
        foundChestplate.set(true);
      }
      else if (stack.is(ModItems.COPPER_LEGGINGS)) {
        foundLeggings.set(true);
      }
      else if (stack.is(ModItems.COPPER_BOOTS)) {
        foundBoots.set(true);
      }
    });

    return foundHelmet.get() && foundChestplate.get() && foundLeggings.get() && foundBoots.get();
  }
}
