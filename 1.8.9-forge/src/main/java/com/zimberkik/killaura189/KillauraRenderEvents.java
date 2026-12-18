package com.zimberkik.killaura189;

import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class KillauraRenderEvents {

    @SubscribeEvent
    public void onCameraSetup(EntityViewRenderEvent.CameraSetup event) {
        if (KillauraMod.isEnabled && KillauraEvents.currentTarget != null) {
            // В 1.8.9 напрямую меняем публичное поле pitch
            event.pitch = 20.0F; 
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type == RenderGameOverlayEvent.ElementType.TEXT) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null) {
                String text = "Killaura: " + (KillauraMod.isEnabled ? "ON" : "OFF");
                int color = KillauraMod.isEnabled ? 0xFF0000 : 0x00FF00; 
                
                int width = mc.fontRendererObj.getStringWidth(text);
                int screenWidth = event.resolution.getScaledWidth();
                
                mc.fontRendererObj.drawStringWithShadow(text, screenWidth - width - 5, 5, color);
            }
        }
    }
}