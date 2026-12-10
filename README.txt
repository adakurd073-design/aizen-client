Aizen Client (Fabric, Minecraft 26.3) -- STEP 1: build setup moved to 26.3 (Java 25, Loom 1.17 no-remap, Gradle 9.6, Mojang names).
STEP 2 (source code still uses 1.21.4 Yarn names and must be ported to Mojang names / new 26.x rendering APIs).

Aizen Client (Fabric, Minecraft 1.21.4)  -- ported from the 1.21.11 version
TITLE SCREEN: custom Aizen purple main menu (static picture, no spinning).
Menu: Right Shift opens the Aizen menu (toggle every feature with buttons).
TOTEM: "Small Totem" shrinks the totem pop animation, "Low Pop Particles" cuts the green particle burst (both ON by default).
SHIELD: "Low Shield" lowers your shield in first person, "Side Shield" moves it to the side.
MENU COLOR: pick your own menu color in the menu (Visuals > Menu Color: Purple, Blue, Cyan, Green, Yellow, Orange, Red, Pink, Rainbow). Settings are saved in config/aizenclient.properties.
HUD POSITIONS: menu > HUD > "Edit HUD Positions": click/tap an element to pick it up, click again to drop it. Saved in the config.
HITBOXES: fast wireframe (one line per edge), max 16 boxes within 40 blocks.
HITREG: "Fresh Hit Target" re-checks your crosshair target right when you click (vanilla reach, no reach/hitbox changes).
Keys: C zoom (hold) | R toggle sprint | B fullbright | H toggle HUD | J potion effects | K coordinates | P ping/server
HUD: keystrokes, CPS, FPS, armor durability, totem count, potion effect timers, coordinates + direction, ping + server address.

MAIN MENU: custom Aizen background (the 6 panorama images in assets/minecraft/textures/gui/title/background/).

BUTTONS: all menu buttons and sliders are dark purple (assets/minecraft/textures/gui/sprites/widget/).

BUILD ON YOUR PHONE (no PC):
1. Make a free account on github.com, create a new repository.
2. Upload ALL files from this zip (keep the folders, incl. the .github folder).
3. Open the Actions tab -> "build" -> wait for the green check.
4. Open that run, download the "aizenclient-jar" artifact, unzip it, and put the .jar in your mods folder
   (needs Fabric Loader + Fabric API for 1.21.4).
If the build fails, copy the red error text to Claude.

COLOR EDITOR (new, v20: picker square + rainbow bar now draw correctly): Right Shift > Visuals column > "Edit All Colors".
Tabs: Menu / Hitbox / HUD / Title. Pick a color on the left, then use the hex box, the color square and the rainbow bar (like a normal color picker).
"Reset this color" restores one, "Reset all" restores everything. Hitbox color has its own entry (Hitbox tab)
and the old "Hitbox Color" button still cycles the presets. Customized colors are saved in config/aizenclient.properties.

MODS TAB: the title screen has a "Mods" tab that opens the Mod Menu mod list (install Mod Menu from Modrinth for 1.21.4
into your mods folder). Without Mod Menu it shows a notice instead of crashing.

v22 SAFE-LOAD: both mixin configs are now optional and every injector is require=0, and the entrypoint
is wrapped, so a mismatch disables only that one feature instead of crashing the launcher. The build also
fails if the jar is incomplete. Install ONLY build/libs/aizenclient-1.0.0.jar (not the -sources jar) and
delete any old clienttweaks jar from the mods folder first.

v23: HITBOXES now only show what you can see (line of sight check, boxes behind walls are hidden, no ESP).
SMALL TOTEM: the vanilla pop is replaced by a small version of the same animation. LOW POP PARTICLES: only 1 in 4
totem particles is kept. Both find what they need by type, not by Minecraft method names, so they keep working
across versions. SIDE SHIELD: shield is tucked low toward the middle (numbers at the top of HeldItemRendererMixin).
In the launcher log, lines starting with [AizenClient] show which hooks really ran.

v24: ALL VISUALS REBUILT to not depend on exact Minecraft method signatures.
 - Low Fire / Low Shield / Side Shield hook the arguments by TYPE (MatrixStack, ItemStack, Hand).
 - Small Totem and Low Pop Particles use no mixins at all (found by type at runtime).
 - Hitboxes only show what is in line of sight.
Look for lines starting with [AizenClient] in the launcher log: each one means that feature's hook really ran.
Delete the OLD jar from the mods folder before installing the new one.

v25 (originally 1.21.11): SMALL TOTEM now learns the pop-up field by watching which item field turns into a totem right after
the server's pop packet (no field names needed). LOW POP PARTICLES now also kills totem particles from inside
Particle.tick() (a method with no arguments). SIDE SHIELD now turns the shield sideways (edge-on) and tucks it low;
change ROT_Y / SIDE_X / SIDE_Y at the top of ShieldShift.java. Log lines starting with [AizenClient] show what ran.


1.21.4 PORT NOTES: HUD is drawn with HudRenderCallback, the custom crosshair is hooked by CrosshairMixin (InGameHud.renderCrosshair),
keybinds use a String category, textures use RenderLayer::getGuiTextured, matrices use push()/pop() (3D MatrixStack).
Build with Loom 1.9 / Gradle 8.12 / Java 21.

v27 (1.21.4): totem-pop crash fix, new menu (No Hurt Cam, Free Look). Small Totem + Low Pop Particles are OFF by default (no menu switch).

COSMETICS (new): Right Shift > Visuals column > "Cosmetics". 12 cosmetics, each with a picture:
Halo, Crown, China Hat, Wings, Sparkles, Cat Ears, Horns, Santa Hat, Cape, Aura Ring, Trail, Name Badge.
They are client-side (only you see them) and show in third person (press F5).
"Cosmetic Color" cycles Theme / Rainbow / Gold / Red / Cyan / Pink / Green / White.
"Theme" row: tap a color square to switch the whole client theme; cosmetics switch to the "Theme" color so they match.
Pictures are in assets/clienttweaks/textures/gui/cosmetics/ (32x32 PNG, replace them to change the look).
Code: Cosmetics.java (drawing), CosmeticsScreen.java (the tab). Settings are saved in the config.
