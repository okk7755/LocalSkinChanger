
package de.chatgpt.localskinchanger;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.awt.EventQueue;
import java.awt.FileDialog;
import java.awt.Frame;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;

public final class SkinEditorScreen extends Screen {
    private TextFieldWidget playerNameField;
    private Path selectedPng;
    private String status = "Wähle einen Spielernamen und eine 64x64-PNG.";

    public SkinEditorScreen() {
        super(Text.literal("Local Skin Changer"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 78;

        playerNameField = new TextFieldWidget(
                this.textRenderer, centerX - 100, top, 200, 20,
                Text.literal("Spielername")
        );
        playerNameField.setMaxLength(16);
        playerNameField.setPlaceholder(Text.literal("Minecraft-Spielername"));
        this.addDrawableChild(playerNameField);

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("PNG-Skin auswählen…"),
                button -> choosePng()
        ).dimensions(centerX - 100, top + 28, 200, 20).build());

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
        ).dimensions(centerX - 100, top + 118, 200, 20).build());

        this.setInitialFocus(playerNameField);
    }

    private void choosePng() {
        status = "Windows-Dateiauswahl wird geöffnet.";

        EventQueue.invokeLater(() -> {
            FileDialog dialog = new FileDialog(
                    (Frame) null,
                    "Minecraft-Skin auswählen",
                    FileDialog.LOAD
            );

            dialog.setFilenameFilter((directory, name) ->
                    name.toLowerCase(Locale.ROOT).endsWith(".png")
            );

            dialog.setVisible(true);

            String fileName = dialog.getFile();
            String directory = dialog.getDirectory();
            dialog.dispose();

            MinecraftClient.getInstance().execute(() -> {
                if (fileName == null || directory == null) {
                    status = "Keine Datei ausgewählt.";
                    return;
                }

                selectedPng = Path.of(directory, fileName);
                status = "Ausgewählt: " + selectedPng.getFileName();
            });
        });
    }

    private void applySkin() {
        String playerName = playerNameField.getText().trim();

        if (playerName.isEmpty()) {
            status = "Bitte zuerst einen Spielernamen eingeben.";
            return;
        }

        if (selectedPng == null) {
            status = "Bitte zuerst eine PNG-Datei auswählen.";
            return;
        }

        try {
            String savedName = SkinStore.assign(playerName, selectedPng);
            status = "Skin für " + savedName + " gespeichert.";
            LocalSkinChangerClient.setStatusMessage(
                    "Skin für " + savedName + " gesetzt."
            );
        } catch (IOException exception) {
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
                this.height / 2 - 112,
                0xFFFFFF
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Nur auf deinem Client sichtbar · Taste O öffnet dieses Menü"),
                this.width / 2,
                this.height / 2 + 72,
                0xAAAAAA
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(status),
                this.width / 2,
                this.height / 2 + 90,
                0xFFFFFF
        );
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(null);
    }
}

