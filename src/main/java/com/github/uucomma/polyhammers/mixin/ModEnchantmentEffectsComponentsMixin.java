package com.github.uucomma.polyhammers.mixin;

import com.github.uucomma.neohammers.common.enchantment.ModEnchantmentEffectComponents;
import com.github.uucomma.neohammers.xplat.registry.RegistryHelper;
import eu.pb4.polymer.core.api.other.PolymerComponent;
import net.minecraft.core.component.DataComponentType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModEnchantmentEffectComponents.class)
public class ModEnchantmentEffectsComponentsMixin {
    @Shadow
    @Final
    private static RegistryHelper<DataComponentType<?>> HELPER;

    @Inject(method = "register", at = @At("TAIL"))
    private static void polyhammers$turnIntoPlastic(CallbackInfo ci) {
        HELPER.forEach((supplier) -> {
            PolymerComponent.registerEnchantmentEffectComponent(supplier.get());
        });
    }
}
