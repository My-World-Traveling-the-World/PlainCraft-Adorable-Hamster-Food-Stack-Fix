package local.plaincraft.hamsterfoodstackfix;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.food.FoodProperties;

public final class DynamicFoodComponentMap implements DataComponentMap {
    private final DataComponentMap base;
    private final Supplier<Integer> nutritionSupplier;
    private final Supplier<Float> saturationSupplier;
    private final Set<DataComponentType<?>> keys;
    private volatile FoodSnapshot cachedFood;

    public DynamicFoodComponentMap(
            DataComponentMap base,
            Supplier<Integer> nutritionSupplier,
            Supplier<Float> saturationSupplier) {
        this.base = base;
        this.nutritionSupplier = nutritionSupplier;
        this.saturationSupplier = saturationSupplier;
        this.keys = createKeySet(base);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        if (type == DataComponents.FOOD) {
            return (T) currentFood();
        }
        return base.get(type);
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        return keys;
    }

    private FoodProperties currentFood() {
        int nutrition = nutritionSupplier.get();
        float saturation = saturationSupplier.get();
        int saturationBits = Float.floatToIntBits(saturation);
        FoodSnapshot snapshot = cachedFood;
        if (snapshot != null
                && snapshot.nutrition() == nutrition
                && snapshot.saturationBits() == saturationBits) {
            return snapshot.properties();
        }

        synchronized (this) {
            snapshot = cachedFood;
            if (snapshot == null
                    || snapshot.nutrition() != nutrition
                    || snapshot.saturationBits() != saturationBits) {
                FoodProperties properties = new FoodProperties.Builder()
                        .nutrition(nutrition)
                        .saturationModifier(saturation)
                        .build();
                snapshot = new FoodSnapshot(nutrition, saturationBits, properties);
                cachedFood = snapshot;
            }
            return snapshot.properties();
        }
    }

    private static Set<DataComponentType<?>> createKeySet(DataComponentMap base) {
        if (base.has(DataComponents.FOOD)) {
            return base.keySet();
        }
        Set<DataComponentType<?>> keys = Collections.newSetFromMap(new IdentityHashMap<>());
        keys.addAll(base.keySet());
        keys.add(DataComponents.FOOD);
        return Collections.unmodifiableSet(keys);
    }

    private record FoodSnapshot(int nutrition, int saturationBits, FoodProperties properties) {
    }
}
