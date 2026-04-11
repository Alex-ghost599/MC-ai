package com.alex.mcaia.ui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public final class MaskedEditBox extends EditBox {
    private boolean revealed;

    public MaskedEditBox(Font font, int x, int y, int width, int height, Component message) {
        super(font, x, y, width, height, message);
        setRevealed(false);
    }

    public void setRevealed(boolean revealed) {
        this.revealed = revealed;
        setFormatter((value, cursor) -> Component.literal(revealed ? value : "*".repeat(value.length())).getVisualOrderText());
    }

    public boolean isRevealed() {
        return revealed;
    }
}
