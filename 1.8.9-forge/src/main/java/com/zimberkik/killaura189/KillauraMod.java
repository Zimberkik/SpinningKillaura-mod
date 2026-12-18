package com.zimberkik.killaura189;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = KillauraMod.MODID, name = KillauraMod.NAME, version = KillauraMod.VERSION, clientSideOnly = true)
public class KillauraMod {
    public static final String MODID = "spinningkillaura";
    public static final String NAME = "Spinning Killaura";
    public static final String VERSION = "3.0.0";

    public static KeyBinding toggleKey;
    public static KeyBinding setupKey;
    public static KeyBinding spawnKey;
    public static boolean isEnabled = false;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("key.killaura.toggle", Keyboard.KEY_R, "key.categories.killaura");
        setupKey = new KeyBinding("key.killaura.setup", Keyboard.KEY_H, "key.categories.killaura");
        spawnKey = new KeyBinding("key.killaura.spawn", Keyboard.KEY_J, "key.categories.killaura");
        
        ClientRegistry.registerKeyBinding(toggleKey);
        ClientRegistry.registerKeyBinding(setupKey);
        ClientRegistry.registerKeyBinding(spawnKey);

        MinecraftForge.EVENT_BUS.register(new KillauraEvents());
        MinecraftForge.EVENT_BUS.register(new KillauraRenderEvents()); 
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            
            // R: Toggle Killaura (ON = Survival, OFF = Creative)
            if (toggleKey.isPressed()) {
                isEnabled = !isEnabled;
                if (Minecraft.getMinecraft().thePlayer != null) {
                    String mode = isEnabled ? "0" : "1"; // 0 - Survival, 1 - Creative
                    Minecraft.getMinecraft().thePlayer.sendChatMessage("/gamemode " + mode);
                }
            }

            // H: Setup environment + Day time
            if (setupKey.isPressed() && Minecraft.getMinecraft().thePlayer != null) {
                EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
                player.sendChatMessage("/time set day");
                player.sendChatMessage("/effect @p saturation 999999 255 true");
                player.sendChatMessage("/effect @p resistance 999999 255 true");
                player.sendChatMessage("/gamerule doMobSpawning false");
                player.sendChatMessage("/kill @e[type=Slime]");
            }

            // J: Spawn armored zombie
            if (spawnKey.isPressed() && Minecraft.getMinecraft().thePlayer != null) {
                EntityPlayerSP player = Minecraft.getMinecraft().thePlayer;
                player.sendChatMessage("/summon Zombie ~ ~ ~ {Equipment:[{},{},{},{id:diamond_chestplate},{id:diamond_helmet}]}");
            }
        }
    }
}