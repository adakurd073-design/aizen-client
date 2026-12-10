package com.clienttweaks;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;

/** Gran Turismo 6 style main menu: top tab bar, hero image, info bar at the bottom. */
public class AizenTitleScreen extends Screen {
    private static final Identifier BG = Identifier.of("clienttweaks", "textures/gui/menu_bg.png");
    private static final int TEX_W = 1280, TEX_H = 720;

    private static final int BAR_H = 34;
    private static final int FOOT_H = 20;

    private static final String[] DESCS = {
            "Play offline in your own worlds.",
            "Join servers and play with friends.",
            "Toggle HUD, zoom, sprint and more.",
            "See and configure your installed mods (Mod Menu).",
            "Video, controls and game settings.",
            "Close the game."
    };
    private final Tab[] tabs = new Tab[6];

    public AizenTitleScreen() {
        super(Text.literal("Aizen Client"));
    }

    /** Flat GT6-style tab: light highlight + accent underline when hovered/selected. */
    private static class Tab extends ButtonWidget implements SelfPaint {
        Tab(int x, int y, int w, int h, Text label, PressAction onPress) {
            super(x, y, w, h, label, onPress, DEFAULT_NARRATION_SUPPLIER);
        }

        @Override
        public void renderWidget(DrawContext ctx, int mouseX, int mouseY, float delta) {
            paint(ctx);
        }

        @Override
        public void paint(DrawContext ctx) {
            boolean hot = this.isHovered() || this.isFocused();
            int x = getX(), y = getY(), w = getWidth(), h = getHeight();
            if (hot) {
                ctx.fillGradient(x, y, x + w, y + h, 0x10FFFFFF, Theme.a(0x40, Theme.light()));
                ctx.fill(x, y + h - 3, x + w, y + h, Theme.light());
            }
            var tr = MinecraftClient.getInstance().textRenderer;
            ctx.drawCenteredTextWithShadow(tr, getMessage(), x + w / 2, y + (h - 8) / 2 - 1,
                    hot ? Colors.get(Colors.BTN_TEXT_HOT) : Colors.get(Colors.TAB_TEXT));
        }
    }

    private String notice;
    private long noticeUntil;

    /** Opens the Mod Menu mod list. Uses reflection so Aizen Client still works without Mod Menu installed. */
    private void openMods(MinecraftClient mc) {
        try {
            Class<?> c = Class.forName("com.terraformersmc.modmenu.gui.ModsScreen");
            mc.setScreen((Screen) c.getConstructor(Screen.class).newInstance(this));
        } catch (Throwable t) {
            notice = "Mod Menu is not installed. Put the Mod Menu .jar in your mods folder.";
            noticeUntil = System.currentTimeMillis() + 4000;
        }
    }

    @Override
    protected void init() {
        MinecraftClient mc = MinecraftClient.getInstance();
        Text[] names = {Text.literal("Singleplayer"), Text.literal("Multiplayer"),
                Text.literal("Aizen Menu"), Text.literal("Mods"), Text.literal("Options"), Text.literal("Quit")};
        // size tabs to their text (equal width), shrink only if the screen is too narrow
        int need = 0;
        for (Text n : names) need = Math.max(need, this.textRenderer.getWidth(n) + 16);
        int tabW = Math.max(40, Math.min(need, (this.width - 90) / 6));
        int x = this.width - tabW * 6 - 6;
        ButtonWidget.PressAction[] acts = {
                b -> mc.setScreen(new SelectWorldScreen(this)),
                b -> mc.setScreen(new MultiplayerScreen(this)),
                b -> mc.setScreen(new AizenMenuScreen()),
                b -> openMods(mc),
                b -> mc.setScreen(new OptionsScreen(this, mc.options)),
                b -> mc.scheduleStop()
        };
        for (int i = 0; i < 6; i++) {
            tabs[i] = new Tab(x + i * tabW, 0, tabW, BAR_H, names[i], acts[i]);
            addDrawableChild(tabs[i]);
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float imgAspect = (float) TEX_W / TEX_H;
        float scrAspect = (float) this.width / this.height;
        int rw = TEX_W, rh = TEX_H, u = 0, v = 0;
        if (scrAspect > imgAspect) {
            rh = (int) (TEX_W / scrAspect);
            v = TEX_H - rh;
        } else {
            rw = (int) (TEX_H * scrAspect);
            u = TEX_W - rw;
        }
        ctx.drawTexture(RenderLayer::getGuiTextured, BG, 0, 0, (float) u, (float) v,
                this.width, this.height, rw, rh, TEX_W, TEX_H);
        // light vignette so the hero image stays bright
        ctx.fillGradient(0, 0, this.width, this.height, 0x10100520, 0x40100520);

        // top bar
        ctx.fillGradient(0, 0, this.width, BAR_H, Colors.get(Colors.BAR_TOP), Colors.get(Colors.BAR_BOT));
        ctx.fill(0, BAR_H, this.width, BAR_H + 1, 0x50FFFFFF);
        ctx.fill(0, BAR_H + 1, this.width, BAR_H + 2, Theme.a(0x30, Theme.accent()));

        // bottom info bar
        ctx.fill(0, this.height - FOOT_H, this.width, this.height, Colors.get(Colors.FOOTER));
        ctx.fill(0, this.height - FOOT_H - 1, this.width, this.height - FOOT_H, 0x50FFFFFF);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        for (Tab t : tabs) if (t != null) t.paint(ctx); // flat GT6 tabs on top
        // logo, top-left
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("AIZEN").formatted(Formatting.BOLD), 12, 9, Colors.get(Colors.TITLE_TEXT));
        ctx.drawTextWithShadow(this.textRenderer, Text.literal("CLIENT"), 12, 19, Theme.light());
        ctx.fill(48, 8, 49, 28, 0x80FFFFFF);

        // hovered tab description in the bottom bar (like GT6)
        String desc = "Select a mode to begin.";
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i] != null && (tabs[i].isHovered() || tabs[i].isFocused())) desc = DESCS[i];
        }
        if (notice != null && System.currentTimeMillis() < noticeUntil) desc = notice;
        int ty = this.height - FOOT_H + (FOOT_H - 8) / 2;
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(desc), 12, ty, Colors.get(Colors.TITLE_DESC));
        String ver = "Minecraft 1.21.4  |  Aizen Client v1.0";
        ctx.drawTextWithShadow(this.textRenderer, Text.literal(ver),
                this.width - this.textRenderer.getWidth(ver) - 10, ty, Colors.get(Colors.TITLE_VER));
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
