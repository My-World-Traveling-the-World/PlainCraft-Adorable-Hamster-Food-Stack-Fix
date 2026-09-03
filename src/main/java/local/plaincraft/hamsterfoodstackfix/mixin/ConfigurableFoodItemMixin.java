package local.plaincraft.hamsterfoodstackfix.mixin;

import java.util.function.Supplier;
import local.plaincraft.hamsterfoodstackfix.DynamicFoodComponentMap;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.dawson.adorablehamsterpets.item.custom.ConfigurableFoodItem", remap = false)
public abstract class ConfigurableFoodItemMixin extends Item {
    @Shadow(remap = false)
    @Final
    private Supplier<Integer> nutritionSupplier;

    @Shadow(remap = false)
    @Final
    private Supplier<Float> saturationSupplier;

    @Unique
    private volatile DataComponentMap plaincraft$stableComponents;

    protected ConfigurableFoodItemMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "method_57347", at = @At("HEAD"), cancellable = true, remap = false)
    private void plaincraft$useStableDynamicComponents(CallbackInfoReturnable<DataComponentMap> callbackInfo) {
        DataComponentMap components = plaincraft$stableComponents;
        if (components == null) {
            synchronized (this) {
                components = plaincraft$stableComponents;
                if (components == null) {
                    components = new DynamicFoodComponentMap(
                            super.components(), nutritionSupplier, saturationSupplier);
                    plaincraft$stableComponents = components;
                }
            }
        }
        callbackInfo.setReturnValue(components);
    }

    @Inject(method = "method_7888", at = @At("HEAD"), cancellable = true, remap = false)
    private void plaincraft$disableClientOnlyFoodPatch(
            ItemStack stack,
            Level level,
            Entity entity,
            int slot,
            boolean selected,
            CallbackInfo callbackInfo) {
        callbackInfo.cancel();
    }
}
