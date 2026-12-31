

package de.chatgpt.localskinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public final class SkinEditorScreen extends Screen {
    private TextFieldWidget playerNameField;
    private TextFieldWidget pngPathField;

    private String status = "Spielernamen und PNG-Pfad eingeben.";

    public SkinEditorScreen() {
        super(Text.literal("Local Skin Changer"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 100;

        playerNameField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100,
                top,
                200,
                20,
                Text.literal("Spielername")
        );
        playerNameField.setMaxLength(16);
        playerNameField.setPlaceholder(
                Text.literal("Minecraft-Spielername")
        );
        this.addDrawableChild(playerNameField);

        pngPathField = new TextFieldWidget(
                this.textRenderer,
                centerX - 100,
                top + 28,
                200,
                20,
                Text.literal("PNG-Pfad")
        );
        pngPathField.setMaxLength(1024);
        pngPathField.setPlaceholder(
                Text.literal("Pfad zur Skin-PNG einfügen")
        );
        this.addDrawableChild(pngPathField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Skin anwenden"),
                button -> applySkin()
        ).dimensions(centerX - 100, top + 56, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Skin zurücksetzen"),
                button -> resetSkin()
        ).dimensions(centerX - 100, top + 84, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Schließen"),
                button -> close()
        ).dimensions(centerX - 100, top + 112, 200, 20).build());

        this.setInitialFocus(playerNameField);
    }

    private void applySkin() {
        String playerName = playerNameField.getText().trim();
        String rawPath = pngPathField.getText().trim();

        if (playerName.isEmpty()) {
            status = "Bitte einen Spielernamen eingeben.";
            return;
        }

        if (rawPath.isEmpty()) {
            status = "Bitte den PNG-Dateipfad eingeben.";
            return;
        }

        // Entfernt Anführungszeichen von Windows "Als Pfad kopieren".
        if (rawPath.startsWith("\"") && rawPath.endsWith("\"")
                && rawPath.length() >= 2) {
            rawPath = rawPath.substring(1, rawPath.length() - 1);
        }

        try {
            Path pngPath = Path.of(rawPath);

            String savedName = SkinStore.assign(playerName, pngPath);

            status = "Skin für " + savedName + " gespeichert.";

            LocalSkinChangerClient.setStatusMessage(
                    "Skin für " + savedName + " gespeichert."
            );

        } catch (IOException | InvalidPathException exception) {
            status = "Fehler: " + exception.getMessage();
        }
    }

    private void resetSkin() {
        String name = playerNameField.getText().trim();

        if (name.isEmpty()) {
            status = "Bitte zuerst einen Spielernamen eingeben.";
            return;
        }

        try {
            boolean removed = SkinStore.remove(name);

            status = removed
                    ? "Lokaler Skin für " + name + " entfernt."
                    : "Für " + name + " ist kein eigener Skin gespeichert.";

        } catch (IOException exception) {
            status = "Fehler: " + exception.getMessage();
        }
    }

    @Override
    public void render(
            DrawContext context,
            int mouseX,
            int mouseY,
            float delta
    ) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                this.title,
                this.width / 2,
                this.height / 2 - 134,
                0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("PNG-Pfad aus dem Windows-Explorer einfügen."),
                this.width / 2,
                this.height / 2 + 57,
                0xAAAAAA
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(status),
                this.width / 2,
                this.height / 2 + 75,
                0xFFFFFF
        );
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}
