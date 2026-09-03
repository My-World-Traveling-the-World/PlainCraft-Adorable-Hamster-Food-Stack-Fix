package local.plaincraft.hamsterfoodstackfix;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HamsterFoodStackFix implements ModInitializer {
    public static final String MOD_ID = "plaincraft_adorable_hamster_food_stack_fix";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Adorable Hamster Pets configurable food stack fix is active");
    }
}
