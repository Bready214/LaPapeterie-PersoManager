package com.persomanager.client;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Génère une copie du skin où seuls les pixels "couleur de peau" sont recolorés
 * (vêtements, cheveux, yeux restent intacts). Une texture par joueur, recréée si le skin ou la couleur change.
 */
public final class SkinTinter {
    private record Entry(ResourceLocation source, int color, ResourceLocation tinted) {}

    private static final Map<UUID, Entry> CACHE = new HashMap<>();
    private static int counter;

    private SkinTinter() {}

    /** @return la texture recolorée, ou null si le skin n'est pas encore lisible. */
    public static ResourceLocation get(UUID player, ResourceLocation skin, int color) {
        Entry e = CACHE.get(player);
        if (e != null && e.source.equals(skin) && e.color == color) return e.tinted;

        NativeImage img = download(skin);
        if (img == null) return null;
        recolor(img, color);

        Minecraft mc = Minecraft.getInstance();
        if (e != null) mc.getTextureManager().release(e.tinted);
        ResourceLocation rl = new ResourceLocation("persomanager", "tinted_skin/" + (counter++));
        mc.getTextureManager().register(rl, new DynamicTexture(img));
        CACHE.put(player, new Entry(skin, color, rl));
        return rl;
    }

    public static void clear() {
        Minecraft mc = Minecraft.getInstance();
        for (Entry e : CACHE.values()) mc.getTextureManager().release(e.tinted);
        CACHE.clear();
    }

    private static NativeImage download(ResourceLocation skin) {
        AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(skin, null);
        if (tex == null) return null;
        RenderSystem.bindTexture(tex.getId());
        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (w <= 0 || h <= 0) return null;
        NativeImage img = new NativeImage(w, h, false);
        img.downloadTexture(0, false);
        return img;
    }

    /** Détecte les pixels de peau (teintes chair) et les remplace par la couleur choisie en gardant les ombres. */
    private static void recolor(NativeImage img, int color) {
        float tr = ((color >> 16) & 255) / 255f, tg = ((color >> 8) & 255) / 255f, tb = (color & 255) / 255f;
        int w = img.getWidth(), h = img.getHeight();
        boolean[] skin = new boolean[w * h];
        double lumSum = 0;
        int n = 0;
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            int c = img.getPixelRGBA(x, y); // ABGR
            if ((c >>> 24) < 16) continue;
            float r = (c & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = ((c >> 16) & 255) / 255f;
            if (isSkin(r, g, b)) {
                skin[y * w + x] = true;
                lumSum += lum(r, g, b);
                n++;
            }
        }
        if (n == 0) return;
        float ref = (float) (lumSum / n);
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            if (!skin[y * w + x]) continue;
            int c = img.getPixelRGBA(x, y);
            float r = (c & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = ((c >> 16) & 255) / 255f;
            float k = lum(r, g, b) / ref; // garde le relief/ombrage du skin d'origine
            int nr = clamp(tr * k), ng = clamp(tg * k), nb = clamp(tb * k);
            img.setPixelRGBA(x, y, (c & 0xFF000000) | (nb << 16) | (ng << 8) | nr);
        }
    }

    private static boolean isSkin(float r, float g, float b) {
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        if (max < 0.2f || max != r) return false;       // trop sombre, ou rouge pas dominant
        float sat = (max - min) / max;
        if (sat < 0.12f || sat > 0.75f) return false;    // gris ou couleurs vives (vêtements)
        float hue = 60f * (g - b) / (max - min);          // rouge dominant -> -60..60
        return hue >= 8f && hue <= 50f && g >= b;        // orangé/chair
    }

    private static float lum(float r, float g, float b) { return 0.299f * r + 0.587f * g + 0.114f * b; }
    private static int clamp(float v) { return Math.max(0, Math.min(255, Math.round(v * 255))); }
}
