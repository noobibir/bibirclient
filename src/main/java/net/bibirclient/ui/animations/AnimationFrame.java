package net.bibirclient.ui.animations;

public class AnimationFrame {
    private float posX;
    private float posY;
    private float posZ;
    private float rotX;
    private float rotY;
    private float rotZ;

    public AnimationFrame(float posX, float posY, float posZ, float rotX, float rotY, float rotZ) {
        this.posX = posX;
        this.posY = posY;
        this.posZ = posZ;
        this.rotX = rotX;
        this.rotY = rotY;
        this.rotZ = rotZ;
    }

    public float getPosX() {return posX;}
    public float getPosY() {return posY;}
    public float getPosZ() {return posZ;}
    public float getRotX() {return rotX;}
    public float getRotY() {return rotY;}
    public float getRotZ() {return rotZ;}

    public AnimationFrame setPosX(float posX) {this.posX = posX; return this;}
    public AnimationFrame setPosY(float posY) {this.posY = posY; return this;}
    public AnimationFrame setPosZ(float posZ) {this.posZ = posZ; return this;}
    public AnimationFrame setRotX(float rotX) {this.rotX = rotX; return this;}
    public AnimationFrame setRotY(float rotY) {this.rotY = rotY; return this;}
    public AnimationFrame setRotZ(float rotZ) {this.rotZ = rotZ; return this;}
}
