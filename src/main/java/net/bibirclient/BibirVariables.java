package net.bibirclient;

import net.minecraft.client.gui.GuiScreen;

// a class for public variables
public class BibirVariables {
    public static boolean noHurtcam = false;
    public static boolean overrideRenderHeadPitch = false;
    public static float renderHeadPitch = 0;
    public static Class<? extends GuiScreen> mainMenu = null;
    public static boolean allowInvMove = false;
    public static int rightClickDelay = 4;
    public static int jumpDelay = 10;
}
