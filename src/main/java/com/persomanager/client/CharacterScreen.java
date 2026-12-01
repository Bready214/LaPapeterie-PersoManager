package com.persomanager.client;

import com.persomanager.CharacterData;
import com.persomanager.CharacterStore;
import com.persomanager.Network;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.function.Consumer;
import java.util.function.Function;

/** Éditeur de personnage : sliders + aperçu 3D qui suit la souris. */
public class CharacterScreen extends Screen {
    private static final int[] SKIN_PRESETS = {0xFFFFFF, 0xFFE0C8, 0xE8B894, 0xC68A5C, 0x8D5A3B, 0x5A3825, 0xB5D6FF, 0xB8F0B0};

    private final CharacterData data;
    private final boolean firstTime;
    private EditBox firstName, lastName, birth, place, pass, pass2;
    /** Page 2 (état civil + boîte mail), seulement à la création. */
    private boolean civil;
    private String error = "";
    private static boolean phone() {
        return net.minecraftforge.fml.ModList.get().isLoaded("minephone");
    }
    private ValueSlider red, green, blue;

    public CharacterScreen(CharacterData current, boolean firstTime) {
        super(Component.literal(firstTime ? "Création de ton personnage" : "Modifier ton personnage"));
        this.data = current.copy();
        this.firstTime = firstTime;
    }

    @Override
    protected void init() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            CharacterStore.previewOwner = mc.player.getUUID();
            CharacterStore.preview = data;
        }
        int x = width / 2 - 170, y = 40, w = 180;
        if (civil) {
            initCivil(x, y);
            return;
        }

        firstName = new EditBox(font, x, y, 87, 18, Component.literal("Prénom"));
        firstName.setMaxLength(16);
        firstName.setHint(Component.literal("Prénom"));
        firstName.setValue(data.firstName);
        firstName.setResponder(s -> data.firstName = s);
        addRenderableWidget(firstName);
        lastName = new EditBox(font, x + 93, y, 87, 18, Component.literal("Nom"));
        lastName.setMaxLength(16);
        lastName.setHint(Component.literal("Nom"));
        lastName.setValue(data.lastName);
        lastName.setResponder(s -> data.lastName = s);
        addRenderableWidget(lastName);
        y += 26;

        addRenderableWidget(new ValueSlider(x, y, w, "Taille", CharacterData.MIN_HEIGHT, CharacterData.MAX_HEIGHT, data.height,
                v -> data.height = v, v -> Math.round(v * 100) + "%  (" + String.format("%.2f", 1.8f * v) + " m)"));
        y += 24;
        addRenderableWidget(new ValueSlider(x, y, w, "Carrure", CharacterData.MIN_WIDTH, CharacterData.MAX_WIDTH, data.width,
                v -> data.width = v, v -> Math.round(v * 100) + "%"));
        y += 24;
        addRenderableWidget(new ValueSlider(x, y, w, "Tête", CharacterData.MIN_HEAD, CharacterData.MAX_HEAD, data.head,
                v -> data.head = v, v -> Math.round(v * 100) + "%"));
        y += 30;

        red = addRenderableWidget(new ValueSlider(x, y, w, "Rouge", 0, 255, (data.skinColor >> 16) & 255, v -> setChannel(16, v), v -> String.valueOf(Math.round(v))));
        y += 24;
        green = addRenderableWidget(new ValueSlider(x, y, w, "Vert", 0, 255, (data.skinColor >> 8) & 255, v -> setChannel(8, v), v -> String.valueOf(Math.round(v))));
        y += 24;
        blue = addRenderableWidget(new ValueSlider(x, y, w, "Bleu", 0, 255, data.skinColor & 255, v -> setChannel(0, v), v -> String.valueOf(Math.round(v))));
        y += 24;

        int pw = w / SKIN_PRESETS.length;
        for (int i = 0; i < SKIN_PRESETS.length; i++) {
            int c = SKIN_PRESETS[i];
            addRenderableWidget(Button.builder(Component.empty(), b -> setColor(c)).bounds(x + i * pw, y, pw - 2, 14).build());
        }
        presetY = y;
        y += 26;

        if (firstTime) addRenderableWidget(Button.builder(Component.literal("Suivant ›"), b -> {
            if (data.firstName.isBlank() || data.lastName.isBlank()) {
                error = "Prénom et nom obligatoires";
                return;
            }
            error = "";
            civil = true;
            rebuildWidgets();
        }).bounds(x, y, 88, 20).build());
        else addRenderableWidget(Button.builder(Component.literal("Valider"), b -> save()).bounds(x, y, 88, 20).build());
        if (firstTime) {
            addRenderableWidget(Button.builder(Component.literal("Par défaut"), b -> resetDefaults()).bounds(x + 92, y, 88, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("Annuler"), b -> onClose()).bounds(x + 92, y, 88, 20).build());
        }
    }

    private int presetY;

    /** État civil (carte d'identité) et mot de passe de la boîte mail. */
    private void initCivil(int x, int y) {
        birth = new EditBox(font, x, y + 12, 180, 18, Component.literal("Naissance"));
        birth.setMaxLength(10);
        birth.setHint(Component.literal("JJ/MM/AAAA"));
        birth.setValue(data.birth);
        birth.setResponder(s -> data.birth = s);
        addRenderableWidget(birth);
        place = new EditBox(font, x, y + 46, 180, 18, Component.literal("Lieu"));
        place.setMaxLength(16);
        place.setHint(Component.literal("Ville de naissance"));
        place.setValue(data.place);
        place.setResponder(s -> data.place = s);
        addRenderableWidget(place);
        String[] sx = {"M", "F", "X"};
        for (int i = 0; i < 3; i++) {
            String v = sx[i];
            addRenderableWidget(Button.builder(Component.literal((v.equals(data.sex) ? "§e" : "") + v), b -> {
                data.sex = v;
                rebuildWidgets();
            }).bounds(x + i * 62, y + 80, 56, 18).build());
        }
        int ny = y + 112;
        if (phone()) {
            pass = new EditBox(font, x, ny + 12, 180, 18, Component.literal("Mot de passe"));
            pass.setMaxLength(30);
            pass.setHint(Component.literal("Mot de passe (4 min.)"));
            pass.setFormatter((s, i) -> net.minecraft.util.FormattedCharSequence.forward("•".repeat(s.length()), net.minecraft.network.chat.Style.EMPTY));
            pass.setValue(data.mailPass);
            pass.setResponder(s -> data.mailPass = s);
            addRenderableWidget(pass);
            pass2 = new EditBox(font, x, ny + 34, 180, 18, Component.literal("Confirmation"));
            pass2.setMaxLength(30);
            pass2.setHint(Component.literal("Confirmer le mot de passe"));
            pass2.setFormatter((s, i) -> net.minecraft.util.FormattedCharSequence.forward("•".repeat(s.length()), net.minecraft.network.chat.Style.EMPTY));
            addRenderableWidget(pass2);
            ny += 60;
        }
        addRenderableWidget(Button.builder(Component.literal("‹ Retour"), b -> {
            civil = false;
            rebuildWidgets();
        }).bounds(x, ny + 10, 88, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Valider"), b -> {
            if (!data.birth.matches("\\d{2}/\\d{2}/\\d{4}")) error = "Date de naissance : JJ/MM/AAAA";
            else if (data.place.isBlank()) error = "Lieu de naissance obligatoire";
            else if (data.sex.isEmpty()) error = "Choisis M, F ou X";
            else if (phone() && data.mailPass.length() < 4) error = "Mot de passe mail : 4 caractères minimum";
            else if (phone() && !data.mailPass.equals(pass2.getValue())) error = "Les mots de passe ne correspondent pas";
            else {
                error = "";
                save();
            }
        }).bounds(x + 92, ny + 10, 88, 20).build());
    }

    private void setChannel(int shift, float v) {
        data.skinColor = (data.skinColor & ~(255 << shift)) | (Math.round(v) << shift);
    }

    private void setColor(int c) {
        data.skinColor = c;
        red.set((c >> 16) & 255);
        green.set((c >> 8) & 255);
        blue.set(c & 255);
    }

    private void resetDefaults() {
        data.height = 1f; data.width = 1f; data.head = 1f;
        rebuildWidgets();
        setColor(0xFFFFFF);
    }

    private void save() {
        data.clamp();
        Network.CHANNEL.sendToServer(new Network.SaveCharacter(data));
        clearPreview();
        Minecraft.getInstance().setScreen(null);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        renderBackground(g);
        g.drawCenteredString(font, title, width / 2, 14, 0xFFFFFF);
        int x = width / 2 - 170;
        super.render(g, mouseX, mouseY, partial);

        if (civil) {
            g.drawString(font, "Date de naissance", x, 40, 0xFFFFFF);
            g.drawString(font, "Lieu de naissance", x, 74, 0xFFFFFF);
            g.drawString(font, "Sexe", x, 108, 0xFFFFFF);
            if (phone()) {
                g.drawString(font, "Boîte mail : " + mailPreview(), x, 152, 0xFFFFAA);
                g.drawString(font, "Ta carte d'identité sera remise à la validation.", x, 140, 0xAAAAAA);
            }
        } else {
            int pw = 180 / SKIN_PRESETS.length;
            for (int i = 0; i < SKIN_PRESETS.length; i++)
                g.fill(x + i * pw + 2, presetY + 2, x + i * pw + pw - 4, presetY + 12, 0xFF000000 | SKIN_PRESETS[i]);
        }
        if (!error.isEmpty()) g.drawCenteredString(font, error, width / 2, height - 28, 0xFF5555);

        // Aperçu
        int px = width / 2 + 90, py = height / 2 + 80;
        g.fill(px - 70, 34, px + 70, py + 20, 0x66000000);
        g.fill(px + 40, 38, px + 64, 50, 0xFF000000 | data.skinColor);
        String name = data.rpName().isEmpty() ? (minecraft.player != null ? minecraft.player.getGameProfile().getName() : "") : data.rpName();
        g.drawCenteredString(font, name, px, 40, 0xFFFFAA);
        if (minecraft.player != null)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, px, py, 55, px - mouseX, py - 90 - mouseY, minecraft.player);
        if (firstTime)
            g.drawCenteredString(font, "Une fois validé, seul un admin pourra t'autoriser à modifier.", width / 2, height - 14, 0xAAAAAA);
    }

    private String mailPreview() {
        String f = java.text.Normalizer.normalize(data.firstName.toLowerCase().trim(), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-");
        String l = java.text.Normalizer.normalize(data.lastName.toLowerCase().trim(), java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .replaceAll("[^a-z0-9]+", "-");
        return f + "." + l + "@minemail.fr";
    }

    @Override
    public boolean shouldCloseOnEsc() { return !firstTime; }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void removed() { clearPreview(); }

    private static void clearPreview() {
        CharacterStore.preview = null;
        CharacterStore.previewOwner = null;
    }

    /** Slider à valeur réelle. */
    private static class ValueSlider extends AbstractSliderButton {
        private final String label;
        private final float min, max;
        private final Consumer<Float> onChange;
        private final Function<Float, String> fmt;

        ValueSlider(int x, int y, int w, String label, float min, float max, float value, Consumer<Float> onChange, Function<Float, String> fmt) {
            super(x, y, w, 20, Component.empty(), (Mth.clamp(value, min, max) - min) / (max - min));
            this.label = label; this.min = min; this.max = max; this.onChange = onChange; this.fmt = fmt;
            updateMessage();
        }

        float real() { return min + (float) value * (max - min); }

        void set(float v) {
            value = (Mth.clamp(v, min, max) - min) / (max - min);
            updateMessage();
        }

        @Override protected void updateMessage() { setMessage(Component.literal(label + " : " + fmt.apply(real()))); }
        @Override protected void applyValue() { onChange.accept(real()); }
    }
}
