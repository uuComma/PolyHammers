package com.github.uucomma.polyhammers.mixin;

import com.github.uucomma.neohammers.NeoHammers;
import com.github.uucomma.neohammers.common.item.ModItems;
import com.github.uucomma.neohammers.xplat.registry.RegistryHelper;
import com.github.uucomma.polyhammers.PolyBaseItem;
import eu.pb4.polymer.core.api.item.PolymerItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModItems.class)
public class ModItemsMixin {
    @Shadow
    @Final
    private static RegistryHelper<Item> HELPER;

    @Inject(method = "register", at = @At("TAIL"))
    private static void polyhammers$turnIntoPlastic(CallbackInfo ci) {
        HELPER.forEach((supplier) -> {
            polyhammers$makePlastic(supplier.get());
        });
    }

    @Unique
    private static void polyhammers$makePlastic(Item item) {
        PolymerItem polymerItem = new PolyBaseItem(item);
        PolymerItem.registerOverlay(item, polymerItem);
    }
}
