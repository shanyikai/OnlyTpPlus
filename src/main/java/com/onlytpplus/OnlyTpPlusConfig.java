package com.onlytpplus;

import net.neoforged.neoforge.common.ModConfigSpec;

public class OnlyTpPlusConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.IntValue BACK_PERMISSION_LEVEL;
    public static final ModConfigSpec.IntValue SPAWN_PERMISSION_LEVEL;
    public static final ModConfigSpec.IntValue WORLDSPAWN_PERMISSION_LEVEL;
    public static final ModConfigSpec.IntValue PLAYER_PERMISSION_LEVEL;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("permission");
        BACK_PERMISSION_LEVEL = builder.comment("Permission level for /otp back (0-4)")
                .defineInRange("back", 0, 0, 4);
        SPAWN_PERMISSION_LEVEL = builder.comment("Permission level for /otp spawn (0-4)")
                .defineInRange("spawn", 0, 0, 4);
        WORLDSPAWN_PERMISSION_LEVEL = builder.comment("Permission level for /otp worldspawn (0-4)")
                .defineInRange("worldspawn", 0, 0, 4);
        PLAYER_PERMISSION_LEVEL = builder.comment("Permission level for /otp <player> (0-4)")
                .defineInRange("player", 0, 0, 4);
        builder.pop();

        SPEC = builder.build();
    }
}
