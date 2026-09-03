# PlainCraft Adorable Hamster Food Stack Fix

Compatibility patch for Adorable Hamster Pets 3.6.0 on Minecraft 1.21.1.

The upstream configurable food items create a new composite component prototype for every independent `ItemStack`. Minecraft compares that prototype while deciding whether two stacks can merge, so the six configurable foods never stack together.

This patch gives each affected item one stable component prototype. Food nutrition and saturation remain live configuration values, while the upstream client-only per-stack component mutation is disabled.

Affected items:

- cucumber
- sliced cucumber
- green beans
- steamed green beans
- hamster food mix
- cheese

The original Adorable Hamster Pets JAR and saved worlds are not modified.
