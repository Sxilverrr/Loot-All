package com.sxilverr.lootall.client;

import com.sxilverr.lootall.Config;
import com.sxilverr.lootall.client.LootHistory.Loot;
import com.sxilverr.lootall.network.LootHistoryMessage;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class LootHistoryScreen extends GuiScreen {
    private static final int WIDTH = 304;
    private static final int MAX_HEIGHT = 204;
    private static final int LIST_WIDTH = 104;
    private static final int LIST_ROW = 26;
    private static final int COLUMNS = 9;
    private static final int SLOT = 18;
    private static final int BAR = 6;
    private static final int ARROW = 3;
    private static final int PAD = 8;
    private static final int BLACK = 0xFF000000;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int TOGGLE_WIDTH = 24;
    private static final int TOGGLE_HEIGHT = 12;
    private static final int KNOB = 10;
    private static final int SLIDE_MILLIS = 120;
    private static final int[] SUN = {0x18, 0x42, 0x3C, 0xBD, 0xBD, 0x3C, 0x42, 0x18};
    private static final int[] MOON = {0x38, 0x70, 0xE0, 0xE0, 0xE1, 0xF3, 0x7E, 0x3C};

    private int body;
    private int light;
    private int shadow;
    private int inset;
    private int insetShadow;
    private int hover;
    private int textColor;
    private float slide = Config.historyDarkMode ? 1 : 0;
    private long lastFrame = System.currentTimeMillis();
    private Loot selected;
    private final Bar listBar = new Bar();
    private final Bar detailBar = new Bar();
    private Bar dragging;
    private int left;
    private int top;
    private int right;
    private int bottom;
    private int contentTop;
    private int contentBottom;
    private int detailLeft;

    public LootHistoryScreen() {
        updateColors();
    }

    private void updateColors() {
        boolean dark = Config.historyDarkMode;
        body = dark ? 0xFF2E2E2E : 0xFFC6C6C6;
        light = dark ? 0xFF5A5A5A : WHITE;
        shadow = dark ? 0xFF1A1A1A : 0xFF555555;
        inset = dark ? 0xFF1E1E1E : 0xFF8B8B8B;
        insetShadow = dark ? 0xFF101010 : 0xFF373737;
        hover = dark ? 0x30FFFFFF : 0x80FFFFFF;
        textColor = dark ? 0xFFD8D8D8 : 0xFF404040;
    }

    @Override
    public void initGui() {
        int panelHeight = Math.min(height - 16, MAX_HEIGHT);
        left = (width - WIDTH) / 2;
        right = left + WIDTH;
        top = (height - panelHeight) / 2;
        bottom = top + panelHeight;
        contentTop = top + 18;
        contentBottom = bottom - PAD;
        detailLeft = left + PAD + LIST_WIDTH + BAR + 6;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);

        panel();
        text(I18n.format("screen.lootall.history"), left + PAD, top + 6, WIDTH - PAD * 3 - TOGGLE_WIDTH, textColor);
        toggle(mouseX, mouseY);

        List<Loot> loots = LootHistory.LOOTS;
        if (loots.isEmpty()) {
            text(I18n.format("screen.lootall.history.empty"),
                    left + PAD, contentTop + 4, WIDTH - PAD * 2, textColor);
            return;
        }
        if (!loots.contains(selected)) {
            selected = loots.get(0);
            detailBar.scroll = 0;
        }
        renderList(loots, mouseX, mouseY);
        renderDetails(mouseX, mouseY);
    }

    private void panel() {
        drawRect(left + 2, top, right - 3, top + 1, BLACK);
        drawRect(left + 1, top + 1, right - 2, top + 2, BLACK);
        drawRect(left, top + 2, right - 1, top + 3, BLACK);
        drawRect(left, top + 3, right, bottom - 3, BLACK);
        drawRect(left + 1, bottom - 3, right, bottom - 2, BLACK);
        drawRect(left + 2, bottom - 2, right - 1, bottom - 1, BLACK);
        drawRect(left + 3, bottom - 1, right - 2, bottom, BLACK);
        drawRect(left + 2, top + 2, right - 2, bottom - 2, body);
        drawRect(left + 2, top + 1, right - 3, top + 3, light);
        drawRect(left + 1, top + 2, left + 3, bottom - 3, light);
        drawRect(left + 3, top + 3, left + 4, top + 4, light);
        drawRect(right - 3, top + 3, right - 1, bottom - 2, shadow);
        drawRect(left + 3, bottom - 3, right - 1, bottom - 2, shadow);
        drawRect(left + 3, bottom - 2, right - 2, bottom - 1, shadow);
        drawRect(right - 4, bottom - 4, right - 3, bottom - 3, shadow);
    }

    private void toggle(int mouseX, int mouseY) {
        long now = System.currentTimeMillis();
        float step = (now - lastFrame) / (float) SLIDE_MILLIS;
        lastFrame = now;
        slide = MathHelper.clamp(slide + (Config.historyDarkMode ? step : -step), 0, 1);

        int x = toggleLeft();
        int y = top + 4;
        box(x, y, x + TOGGLE_WIDTH, y + TOGGLE_HEIGHT, 1, insetShadow, light, inset);
        icon(MOON, x + 2, y + 2, 0xFFE6E6F0);
        icon(SUN, x + TOGGLE_WIDTH - 10, y + 2, 0xFFFFDC3C);
        int knob = x + 1 + Math.round(slide * (TOGGLE_WIDTH - 2 - KNOB));
        box(knob, y + 1, knob + KNOB, y + 1 + KNOB, 1, light, shadow, body);
        if (overToggle(mouseX, mouseY)) {
            drawRect(knob + 1, y + 2, knob + KNOB - 1, y + KNOB, hover);
        }
    }

    private void icon(int[] rows, int x, int y, int color) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                if ((rows[row] >> (7 - column) & 1) == 1) {
                    drawRect(x + column, y + row, x + column + 1, y + row + 1, color);
                }
            }
        }
    }

    private int toggleLeft() {
        return right - PAD - TOGGLE_WIDTH;
    }

    private boolean overToggle(double mouseX, double mouseY) {
        return mouseX >= toggleLeft() && mouseX < toggleLeft() + TOGGLE_WIDTH
                && mouseY >= top + 4 && mouseY < top + 4 + TOGGLE_HEIGHT;
    }

    private void renderList(List<Loot> loots, int mouseX, int mouseY) {
        int x = left + PAD;
        int visible = listRows();
        listBar.layout(x + LIST_WIDTH, contentTop, LIST_ROW, visible, loots.size());
        int hovered = lootAt(mouseX, mouseY);
        for (int i = listBar.scroll; i < Math.min(loots.size(), listBar.scroll + visible); i++) {
            Loot loot = loots.get(i);
            int y = contentTop + (i - listBar.scroll) * LIST_ROW;
            if (loot == selected) {
                box(x, y, x + LIST_WIDTH, y + LIST_ROW, 1, insetShadow, light, inset);
            } else {
                box(x, y, x + LIST_WIDTH, y + LIST_ROW, 1, light, shadow, body);
            }
            if (i == hovered) {
                drawRect(x + 1, y + 1, x + LIST_WIDTH - 1, y + LIST_ROW - 1, hover);
            }
            int color = loot == selected ? WHITE : textColor;
            String items = count(loot.items, "item");
            text(loot.auto ? I18n.format("screen.lootall.history.auto", items) : items,
                    x + 4, y + 4, LIST_WIDTH - 8, color);
            text(age(loot.time), x + 4, y + 15, LIST_WIDTH - 8, color);
        }
        listBar.render();
    }

    private void renderDetails(int mouseX, int mouseY) {
        int y = contentTop;
        if (selected.transfer != null) {
            text(I18n.format("message.lootall.transferred", selected.transfer.getUnformattedText()),
                    detailLeft, y + 1, COLUMNS * SLOT, textColor);
            y += 12;
        }

        List<Object> rows = new ArrayList<>();
        for (LootHistoryMessage source : selected.sources) {
            rows.add(source);
            for (int i = 0; i < source.items.size(); i += COLUMNS) {
                rows.add(source.items.subList(i, Math.min(source.items.size(), i + COLUMNS)));
            }
        }
        int visible = Math.max(1, (contentBottom - y) / SLOT);
        detailBar.layout(detailLeft + COLUMNS * SLOT + 2, y, SLOT, visible, rows.size());
        detailBar.render();

        ItemStack hovered = null;
        for (int i = detailBar.scroll; i < Math.min(rows.size(), detailBar.scroll + visible); i++, y += SLOT) {
            Object row = rows.get(i);
            if (row instanceof LootHistoryMessage) {
                LootHistoryMessage source = (LootHistoryMessage) row;
                String pos = " (" + source.pos.getX() + ", " + source.pos.getY() + ", " + source.pos.getZ() + ")";
                text(trim(source.name.getUnformattedText(), COLUMNS * SLOT - fontRenderer.getStringWidth(pos)) + pos,
                        detailLeft, y + 7, COLUMNS * SLOT, textColor);
                continue;
            }
            int x = detailLeft;
            for (Object entry : (List<?>) row) {
                ItemStack stack = (ItemStack) entry;
                box(x, y, x + SLOT, y + SLOT, 1, insetShadow, light, inset);
                if (mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT) {
                    drawRect(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, hover);
                    hovered = stack;
                }
                item(stack, x + 1, y + 1);
                x += SLOT;
            }
        }
        if (hovered != null) {
            renderToolTip(hovered, mouseX, mouseY);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == KeyBindings.LOOT_HISTORY.getKeyCode() && KeyBindings.LOOT_HISTORY.getKeyModifier().isActive(null)) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (!click(mouseX, mouseY)) {
            super.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long heldMillis) {
        if (dragging != null) {
            dragging.dragTo(mouseY);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int button) {
        dragging = null;
        super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            Bar bar = Mouse.getEventX() * width / mc.displayWidth < detailLeft ? listBar : detailBar;
            bar.scroll -= Integer.signum(wheel);
        }
    }

    private boolean click(double mouseX, double mouseY) {
        if (overToggle(mouseX, mouseY)) {
            Config.setHistoryDarkMode(!Config.historyDarkMode);
            updateColors();
            mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1.0F));
            return true;
        }
        if (listBar.click(mouseX, mouseY) || detailBar.click(mouseX, mouseY)) {
            return true;
        }
        int index = lootAt(mouseX, mouseY);
        if (index < 0) {
            return false;
        }
        selected = LootHistory.LOOTS.get(index);
        detailBar.scroll = 0;
        return true;
    }

    private int lootAt(double mouseX, double mouseY) {
        int x = left + PAD;
        if (mouseX < x || mouseX >= x + LIST_WIDTH
                || mouseY < contentTop || mouseY >= contentTop + listRows() * LIST_ROW) {
            return -1;
        }
        int index = listBar.scroll + (int) (mouseY - contentTop) / LIST_ROW;
        return index < LootHistory.LOOTS.size() ? index : -1;
    }

    private int listRows() {
        return Math.max(1, (contentBottom - contentTop) / LIST_ROW);
    }

    private static String count(int amount, String word) {
        return amount + " " + I18n.format("message.lootall." + word + (amount == 1 ? "" : "s"));
    }

    private static String age(long time) {
        long seconds = Math.max(0, System.currentTimeMillis() - time) / 1000;
        if (seconds < 60) {
            return I18n.format("screen.lootall.history.seconds", seconds);
        }
        if (seconds < 3600) {
            return I18n.format("screen.lootall.history.minutes", seconds / 60);
        }
        return I18n.format("screen.lootall.history.hours", seconds / 3600);
    }

    private void arrow(int x, int y, boolean up) {
        for (int row = 0; row < ARROW; row++) {
            int indent = up ? ARROW - 1 - row : row;
            drawRect(x + indent, y + row, x + BAR - indent, y + row + 1, textColor);
        }
    }

    private void box(int x1, int y1, int x2, int y2, int edge, int light, int dark, int body) {
        drawRect(x1, y1, x2, y2, dark);
        drawRect(x1, y1, x2 - edge, y2 - edge, light);
        drawRect(x1 + edge, y1 + edge, x2 - edge, y2 - edge, body);
    }

    private String trim(String value, int maxWidth) {
        return fontRenderer.getStringWidth(value) <= maxWidth ? value
                : fontRenderer.trimStringToWidth(value, maxWidth - fontRenderer.getStringWidth("...")) + "...";
    }

    private void text(String value, int x, int y, int maxWidth, int color) {
        fontRenderer.drawString(trim(value, maxWidth), x, y, color);
    }

    private void item(ItemStack stack, int x, int y) {
        RenderHelper.enableGUIStandardItemLighting();
        itemRender.renderItemAndEffectIntoGUI(stack, x, y);
        itemRender.renderItemOverlays(fontRenderer, stack, x, y);
        RenderHelper.disableStandardItemLighting();
    }

    private final class Bar {
        private int x;
        private int from;
        private int to;
        private int visible;
        private int total;
        private int scroll;
        private double grab;

        private void layout(int x, int from, int rowHeight, int visible, int total) {
            this.x = x;
            this.from = from;
            this.to = from + visible * rowHeight;
            this.visible = visible;
            this.total = total;
            scroll = MathHelper.clamp(scroll, 0, Math.max(0, total - visible));
        }

        private int trackTop() {
            return from + ARROW + 2;
        }

        private int trackBottom() {
            return to - ARROW - 2;
        }

        private int size() {
            return Math.max(8, (trackBottom() - trackTop()) * visible / total);
        }

        private int travel() {
            return trackBottom() - trackTop() - size();
        }

        private int thumb() {
            return trackTop() + travel() * scroll / (total - visible);
        }

        private void render() {
            if (total <= visible) {
                return;
            }
            if (scroll > 0) {
                arrow(x, from, true);
            }
            if (scroll < total - visible) {
                arrow(x, to - ARROW, false);
            }
            drawRect(x, trackTop(), x + BAR, trackBottom(), inset);
            box(x, thumb(), x + BAR, thumb() + size(), 1, light, shadow, body);
        }

        private boolean click(double mouseX, double mouseY) {
            if (total <= visible || mouseX < x || mouseX >= x + BAR || mouseY < from || mouseY >= to) {
                return false;
            }
            if (mouseY < trackTop()) {
                scroll--;
            } else if (mouseY >= trackBottom()) {
                scroll++;
            } else {
                double offset = mouseY - thumb();
                grab = offset >= 0 && offset < size() ? offset : size() / 2.0;
                dragging = this;
                dragTo(mouseY);
            }
            return true;
        }

        private void dragTo(double mouseY) {
            double position = (mouseY - grab - trackTop()) / Math.max(1, travel());
            scroll = MathHelper.clamp((int) Math.round(position * (total - visible)), 0, total - visible);
        }
    }
}
