package com.sxilverr.lootall.client;

import com.sxilverr.lootall.Text;
import com.sxilverr.lootall.client.LootHistory.Loot;
import com.sxilverr.lootall.config.LootConfig;
import com.sxilverr.lootall.core.LootRecord;
import com.sxilverr.lootall.platform.LootPlatform;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=1.20 {
import net.minecraft.client.gui.GuiGraphics;
//?} else {
/*import com.mojang.blaze3d.vertex.PoseStack;*/
//?}
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
/*import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
*///?}
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class LootHistoryScreen extends Screen {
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

    //? if >=1.20 {
    private GuiGraphics graphics;
    //?} else {
    /*private PoseStack graphics;*/
    //?}
    private final KeyMapping key;
    private int body;
    private int light;
    private int shadow;
    private int inset;
    private int insetShadow;
    private int hover;
    private int textColor;
    private float slide = LootConfig.historyDarkMode ? 1 : 0;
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

    private LootHistoryScreen(KeyMapping key) {
        super(Text.translatable("screen.lootall.history"));
        this.key = key;
        updateColors();
    }

    public static void open(KeyMapping key) {
        Minecraft.getInstance().setScreen(new LootHistoryScreen(key));
    }

    private void updateColors() {
        boolean dark = LootConfig.historyDarkMode;
        body = dark ? 0xFF2E2E2E : 0xFFC6C6C6;
        light = dark ? 0xFF5A5A5A : WHITE;
        shadow = dark ? 0xFF1A1A1A : 0xFF555555;
        inset = dark ? 0xFF1E1E1E : 0xFF8B8B8B;
        insetShadow = dark ? 0xFF101010 : 0xFF373737;
        hover = dark ? 0x30FFFFFF : 0x80FFFFFF;
        textColor = dark ? 0xFFD8D8D8 : 0xFF404040;
    }

    @Override
    protected void init() {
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
    public boolean isPauseScreen() {
        return false;
    }

    //? if >=1.20 {
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    //?} else {
    /*@Override
    public void render(PoseStack graphics, int mouseX, int mouseY, float partialTick) {
    *///?}
        this.graphics = graphics;
        //? if <1.20.2 {
        renderBackground(graphics);
        //?}
        super.render(graphics, mouseX, mouseY, partialTick);

        panel();
        text(title.getString(), left + PAD, top + 6, WIDTH - PAD * 3 - TOGGLE_WIDTH, textColor);
        toggle(mouseX, mouseY);

        List<Loot> loots = LootHistory.LOOTS;
        if (loots.isEmpty()) {
            text(Text.translatable("screen.lootall.history.empty").getString(),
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
        fill(left + 2, top, right - 3, top + 1, BLACK);
        fill(left + 1, top + 1, right - 2, top + 2, BLACK);
        fill(left, top + 2, right - 1, top + 3, BLACK);
        fill(left, top + 3, right, bottom - 3, BLACK);
        fill(left + 1, bottom - 3, right, bottom - 2, BLACK);
        fill(left + 2, bottom - 2, right - 1, bottom - 1, BLACK);
        fill(left + 3, bottom - 1, right - 2, bottom, BLACK);
        fill(left + 2, top + 2, right - 2, bottom - 2, body);
        fill(left + 2, top + 1, right - 3, top + 3, light);
        fill(left + 1, top + 2, left + 3, bottom - 3, light);
        fill(left + 3, top + 3, left + 4, top + 4, light);
        fill(right - 3, top + 3, right - 1, bottom - 2, shadow);
        fill(left + 3, bottom - 3, right - 1, bottom - 2, shadow);
        fill(left + 3, bottom - 2, right - 2, bottom - 1, shadow);
        fill(right - 4, bottom - 4, right - 3, bottom - 3, shadow);
    }

    private void toggle(int mouseX, int mouseY) {
        long now = System.currentTimeMillis();
        float step = (now - lastFrame) / (float) SLIDE_MILLIS;
        lastFrame = now;
        slide = Mth.clamp(slide + (LootConfig.historyDarkMode ? step : -step), 0, 1);

        int x = toggleLeft();
        int y = top + 4;
        box(x, y, x + TOGGLE_WIDTH, y + TOGGLE_HEIGHT, 1, insetShadow, light, inset);
        icon(MOON, x + 2, y + 2, 0xFFE6E6F0);
        icon(SUN, x + TOGGLE_WIDTH - 10, y + 2, 0xFFFFDC3C);
        int knob = x + 1 + Math.round(slide * (TOGGLE_WIDTH - 2 - KNOB));
        box(knob, y + 1, knob + KNOB, y + 1 + KNOB, 1, light, shadow, body);
        if (overToggle(mouseX, mouseY)) {
            fill(knob + 1, y + 2, knob + KNOB - 1, y + KNOB, hover);
        }
    }

    private void icon(int[] rows, int x, int y, int color) {
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                if ((rows[row] >> (7 - column) & 1) == 1) {
                    fill(x + column, y + row, x + column + 1, y + row + 1, color);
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
                fill(x + 1, y + 1, x + LIST_WIDTH - 1, y + LIST_ROW - 1, hover);
            }
            int color = loot == selected ? WHITE : textColor;
            String items = count(loot.items, "item");
            text(loot.auto ? Text.translatable("screen.lootall.history.auto", items).getString() : items,
                    x + 4, y + 4, LIST_WIDTH - 8, color);
            text(age(loot.time), x + 4, y + 15, LIST_WIDTH - 8, color);
        }
        listBar.render();
    }

    private void renderDetails(int mouseX, int mouseY) {
        int y = contentTop;
        if (selected.transfer != null) {
            text(Text.translatable("message.lootall.transferred", selected.transfer).getString(),
                    detailLeft, y + 1, COLUMNS * SLOT, textColor);
            y += 12;
        }

        List<Object> rows = new ArrayList<>();
        for (LootRecord.Source source : selected.sources) {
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
            if (row instanceof LootRecord.Source) {
                LootRecord.Source source = (LootRecord.Source) row;
                String pos = " (" + source.pos.getX() + ", " + source.pos.getY() + ", " + source.pos.getZ() + ")";
                text(trim(source.name.getString(), COLUMNS * SLOT - font.width(pos)) + pos,
                        detailLeft, y + 7, COLUMNS * SLOT, textColor);
                continue;
            }
            int x = detailLeft;
            for (Object entry : (List<?>) row) {
                ItemStack stack = (ItemStack) entry;
                box(x, y, x + SLOT, y + SLOT, 1, insetShadow, light, inset);
                if (mouseX >= x && mouseX < x + SLOT && mouseY >= y && mouseY < y + SLOT) {
                    fill(x + 1, y + 1, x + SLOT - 1, y + SLOT - 1, hover);
                    hovered = stack;
                }
                item(stack, x + 1, y + 1);
                x += SLOT;
            }
        }
        if (hovered != null) {
            tooltip(hovered, mouseX, mouseY);
        }
    }

    //? if >=1.21.9 {
    /*@Override
    public boolean keyPressed(KeyEvent event) {
        if (key.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }
    *///?} else {
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (key.matches(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    //?}

    //? if >=1.21.9 {
    /*@Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return click(event.x(), event.y()) || super.mouseClicked(event, doubleClick);
    }
    *///?} else {
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return click(mouseX, mouseY) || super.mouseClicked(mouseX, mouseY, button);
    }
    //?}

    //? if >=1.21.9 {
    /*@Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        return drag(event.y()) || super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }
    *///?} else {
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return drag(mouseY) || super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }
    //?}

    //? if >=1.20.2 {
    /*@Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return scroll(mouseX, scrollY);
    }
    *///?} else {
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        return scroll(mouseX, scrollY);
    }
    //?}

    private boolean click(double mouseX, double mouseY) {
        if (overToggle(mouseX, mouseY)) {
            LootPlatform.INSTANCE.setHistoryDarkMode(!LootConfig.historyDarkMode);
            updateColors();
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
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

    private boolean drag(double mouseY) {
        if (dragging == null) {
            return false;
        }
        dragging.dragTo(mouseY);
        return true;
    }

    private boolean scroll(double mouseX, double amount) {
        int rows = -(int) Math.signum(amount);
        if (mouseX < detailLeft) {
            listBar.scroll += rows;
        } else {
            detailBar.scroll += rows;
        }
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
        return amount + " " + Text.translatable("message.lootall." + word + (amount == 1 ? "" : "s")).getString();
    }

    private static String age(long time) {
        long seconds = Math.max(0, System.currentTimeMillis() - time) / 1000;
        if (seconds < 60) {
            return Text.translatable("screen.lootall.history.seconds", seconds).getString();
        }
        if (seconds < 3600) {
            return Text.translatable("screen.lootall.history.minutes", seconds / 60).getString();
        }
        return Text.translatable("screen.lootall.history.hours", seconds / 3600).getString();
    }

    private void arrow(int x, int y, boolean up) {
        for (int row = 0; row < ARROW; row++) {
            int indent = up ? ARROW - 1 - row : row;
            fill(x + indent, y + row, x + BAR - indent, y + row + 1, textColor);
        }
    }

    private void box(int x1, int y1, int x2, int y2, int edge, int light, int dark, int body) {
        fill(x1, y1, x2, y2, dark);
        fill(x1, y1, x2 - edge, y2 - edge, light);
        fill(x1 + edge, y1 + edge, x2 - edge, y2 - edge, body);
    }

    private String trim(String value, int maxWidth) {
        return font.width(value) <= maxWidth ? value
                : font.plainSubstrByWidth(value, maxWidth - font.width("...")) + "...";
    }

    private void text(String value, int x, int y, int maxWidth, int color) {
        String line = trim(value, maxWidth);
        //? if >=1.20 {
        graphics.drawString(font, line, x, y, color, false);
        //?} else {
        /*font.draw(graphics, line, x, y, color);*/
        //?}
    }

    private void fill(int x1, int y1, int x2, int y2, int color) {
        //? if >=1.20 {
        graphics.fill(x1, y1, x2, y2, color);
        //?} else {
        /*fill(graphics, x1, y1, x2, y2, color);*/
        //?}
    }

    private void item(ItemStack stack, int x, int y) {
        //? if >=1.20 {
        graphics.renderItem(stack, x, y);
        graphics.renderItemDecorations(font, stack, x, y);
        //?} else {
        /*minecraft.getItemRenderer().renderAndDecorateItem(stack, x, y);
        minecraft.getItemRenderer().renderGuiItemDecorations(font, stack, x, y);*/
        //?}
    }

    private void tooltip(ItemStack stack, int x, int y) {
        //? if >=1.21.6 {
        /*graphics.setTooltipForNextFrame(font, stack, x, y);
        *///?} else if >=1.20 {
        graphics.renderTooltip(font, stack, x, y);
        //?} else {
        /*renderTooltip(graphics, stack, x, y);*/
        //?}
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
            scroll = Mth.clamp(scroll, 0, Math.max(0, total - visible));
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
            fill(x, trackTop(), x + BAR, trackBottom(), inset);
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
            scroll = Mth.clamp((int) Math.round(position * (total - visible)), 0, total - visible);
        }
    }
}
