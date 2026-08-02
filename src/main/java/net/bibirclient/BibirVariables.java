package net.bibirclient;

import net.minecraft.client.gui.GuiScreen;

// a class for public variables
public class BibirVariables {
    public static boolean phasing = false;
    public static boolean phasingVert = false;
    public static boolean phaseSneak = false;
    public static boolean allowBlockBreaking = false;
    public static boolean cameraClip = false;
    public static boolean noHurtcam = false;
    public static boolean overrideRenderHeadPitch = false;
    public static float renderHeadPitch = 0;
    public static Class<? extends GuiScreen> mainMenu = null;
    public static boolean allowInvMove = false;
    public static int rightClickDelay = 4;
    public static int jumpDelay = 10;
}
