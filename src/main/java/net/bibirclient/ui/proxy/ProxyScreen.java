package net.bibirclient.ui.proxy;

import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioSocketChannel;
import net.bibirclient.socks5.Socks5Globals;
import net.bibirclient.socks5.Socks5Handler;
import net.bibirclient.socks5.Socks5Interceptor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

import java.io.IOException;

public class ProxyScreen extends GuiScreen {
    private final GuiScreen parentScreen;

    private GuiTextField ip;
    private GuiTextField port;
    private GuiTextField user;
    private GuiTextField pass;

    private GuiButton connectButton;

    public ProxyScreen(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        super.initGui();

        int x = this.width / 2 - 100;

        ip = new GuiTextField(0, Minecraft.getMinecraft().fontRendererObj, x, 106, 200, 20);
        port = new GuiTextField(1, Minecraft.getMinecraft().fontRendererObj, x, 131, 200, 20);
        user = new GuiTextField(2, Minecraft.getMinecraft().fontRendererObj, x, 156, 200, 20);
        pass = new GuiTextField(3, Minecraft.getMinecraft().fontRendererObj, x, 181, 200, 20);

        ip.setText(Socks5Globals.ip);
        port.setText(String.valueOf(Socks5Globals.port));
        user.setText(Socks5Globals.user);
        pass.setText(Socks5Globals.pass);

        connectButton = new GuiButton(4, x, 206, 200, 20, "Connect");

        buttonList.clear();
        buttonList.add(connectButton);

        updateConnectTerxt();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parentScreen);
            return;
        }

        this.ip.textboxKeyTyped(typedChar, keyCode);
        this.port.textboxKeyTyped(typedChar, keyCode);
        this.user.textboxKeyTyped(typedChar, keyCode);
        this.pass.textboxKeyTyped(typedChar, keyCode);
    }

    private void updateConnectTerxt() {
        if (Socks5Globals.proxyEnabled) {
            connectButton.displayString = "Disconnect";
        }else {
            connectButton.displayString = "Connect";
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.ip.mouseClicked(mouseX, mouseY, mouseButton);
        this.port.mouseClicked(mouseX, mouseY, mouseButton);
        this.user.mouseClicked(mouseX, mouseY, mouseButton);
        this.pass.mouseClicked(mouseX, mouseY, mouseButton);


        Socks5Globals.ip = this.ip.getText();
        try {
            Socks5Globals.port = Integer.parseInt(this.port.getText());
        } catch (Exception e) {
            this.port.setText(String.valueOf(Socks5Globals.port));
        }
        Socks5Globals.user = this.user.getText();
        Socks5Globals.pass = this.pass.getText();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        super.actionPerformed(button);

        if (button == connectButton) {
            Socks5Globals.proxyEnabled = !Socks5Globals.proxyEnabled;
            updateConnectTerxt();
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        ip.updateCursorCounter();
        port.updateCursorCounter();
        user.updateCursorCounter();
        pass.updateCursorCounter();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(0, 0, this.width, this.height, 0xFF000000);
        super.drawScreen(mouseX, mouseY, partialTicks);

        ip.drawTextBox();
        port.drawTextBox();
        user.drawTextBox();
        pass.drawTextBox();
    }
}
