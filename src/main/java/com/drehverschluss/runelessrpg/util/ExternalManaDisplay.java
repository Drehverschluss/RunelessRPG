package com.drehverschluss.runelessrpg.util;

import com.drehverschluss.runelessrpg.RunelessRPG;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

/**
 * Id of the mod that shows the mana instead of RunelessRPG (null = RunelessRPG's own display). While it is set, the bar,
 * the number and their hover tooltip are off and the layout editor only shows a note; the saved layout is not touched.
 * Plain class without client imports; ignored on a dedicated server.
 */
public final class ExternalManaDisplay {
    @Nullable
    private static volatile String modId;

    private ExternalManaDisplay() {}

    @Nullable
    public static String modId() {
        return modId;
    }

    public static boolean isActive() {
        return modId != null;
    }

    /** The last call wins; null or a blank id gives the display back to RunelessRPG. Only changes are logged. */
    public static synchronized void set(@Nullable String id) {
        if (FMLEnvironment.dist.isDedicatedServer()) {
            return;
        }
        String next = id == null || id.isBlank() ? null : id;
        String old = modId;
        if (next == null ? old == null : next.equals(old)) {
            return;
        }
        modId = next;
        if (next != null) {
            RunelessRPG.LOGGER.info("The mana display is now provided by {}, RunelessRPG's own display is off", next);
        } else {
            RunelessRPG.LOGGER.info("The mana display was given back by {}, RunelessRPG's own display is on again", old);
        }
    }
}
