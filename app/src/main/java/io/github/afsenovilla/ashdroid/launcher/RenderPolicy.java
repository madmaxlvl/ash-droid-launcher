package io.github.afsenovilla.ashdroid.launcher;

import java.util.Locale;

/** Select renderer paths without changing the game's resolution or timing. */
public final class RenderPolicy {
    private RenderPolicy() {}
    public static boolean isAdreno(String renderer) {
        return renderer != null && renderer.toLowerCase(Locale.ROOT).contains("adreno");
    }
    public static boolean nativeBlitting(String renderer, boolean requested) {
        // Shader copies avoid the driver's framebuffer-blit path for Thor/Adreno.
        return requested && !isAdreno(renderer);
    }
    public static boolean textUploadFix(String renderer, boolean requested) {
        // Only text uses this switch. Huge software tilesets retain their existing
        // upload path instead of being sent through an oversized scratch texture.
        return requested || isAdreno(renderer);
    }
}
