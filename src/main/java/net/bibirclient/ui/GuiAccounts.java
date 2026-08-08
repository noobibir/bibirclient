package net.bibirclient.ui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.bibirclient.BibirClient;
import net.bibirclient.BibirVariables;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiLabel;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.Session;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

class Account {
    public final Session session;
    public final NetworkPlayerInfo info;

    public Account (Session s) {
        session = s;
        info = new NetworkPlayerInfo(session.getProfile());
        info.getLocationSkin(); // load skin and cape
    }
}

public class GuiAccounts extends GuiScreen {
    private final GuiScreen parentScreen;
    private GuiScreen selectedScreen = null;
    private GuiButton tokenLogin;
    private GuiButton addButton;
    private GuiTextField input;
    private int accInd = -1;
    boolean token = false;
    boolean addGuiVisible = false;
    boolean directLogin = false;

    private final List<Account> accounts = new ArrayList<>();

    public GuiAccounts(GuiScreen parent) {
        this.parentScreen = parent;
        try {
            if (BibirVariables.mainMenu != null) {
                selectedScreen = BibirVariables.mainMenu.newInstance();
            }
        } catch (IllegalAccessException | InstantiationException e) {
            selectedScreen = null;
        }
    }

    @Override
    public void setWorldAndResolution(Minecraft mc, int width, int height) {
        super.setWorldAndResolution(mc, width, height);
        if (selectedScreen != null) {
            selectedScreen.setWorldAndResolution(mc, width, height);
        }
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        this.input.updateCursorCounter();
        if (selectedScreen != null) {
            selectedScreen.updateScreen();
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parentScreen);
        }
        if (addGuiVisible) {
            this.input.textboxKeyTyped(typedChar, keyCode);
        }
        else {
            if (keyCode == Keyboard.KEY_DOWN) {
                accInd ++;
            }
            if (keyCode == Keyboard.KEY_UP) {
                accInd --;
            }
            if (accInd < 0) {
                accInd = 0;
            }
            if (accInd >= accounts.size()) {
                accInd = accounts.size() - 1;
            }
        }
    }

    @Override
    public void initGui() {
        buttonList.clear();
        buttonList.add(new GuiButton(0, 10, 10, 100, 20, "add"));
        buttonList.add(new GuiButton(1, 10, 35, 100, 20, "remove"));
        buttonList.add(new GuiButton(2, 10, 60, 100, 20, "login"));
        buttonList.add(new GuiButton(3, 10, 85, 100, 20, "direct login"));
        tokenLogin = new GuiButton(4, width / 2 - 50, height / 2, 100, 15, "login type: cracked");
        addButton = new GuiButton(5, width / 2 - 50, height / 2 + 20, 100, 15, "add account");
        if (addGuiVisible) {
            buttonList.add(tokenLogin);
        }
        input = new GuiTextField(0, fontRendererObj, width / 2 - 50, height / 2 - 20, 100, 15);
        input.setFocused(true);

        try {
            BufferedReader br = new BufferedReader(new FileReader(BibirClient.INSTANCE.accountsFile));
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(":");
                if (data.length != 2) {
                    continue;
                }
                Session s = null;
                if (data[0].equals("cracked")) {
                    String username = data[1];
                    s = loginUsername(username);
                }
                else if (data[0].equals("token")) {
                    String token = data[1];
                    s = loginToken(token);
                }
                if (s == null) {
                    continue;
                }
                accounts.add(new Account(s));
            }
            br.close();
        } catch (Exception ignored) {}
    }

    @Override
    public void onGuiClosed() {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(BibirClient.INSTANCE.accountsFile));
            for (Account a : accounts) {
                if (a.session.getToken().equals("0")) {
                    bw.write("cracked:" + a.session.getUsername() + "\n");
                }
                else {
                    bw.write("token:" + a.session.getToken() + "\n");
                }
            }
            bw.close();
        } catch (Exception ignored) {}
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id == 0) {
            addGuiVisible = true;
            directLogin = false;
            addButton.displayString = "add account";
            buttonList.add(tokenLogin);
            buttonList.add(addButton);
        }
        if (button.id == 1) {
            if (!accounts.isEmpty() && accInd != -1) {
                accounts.remove(accInd);
            }
            if (accInd >= accounts.size()) {
                accInd = accounts.size() - 1;
            }
        }
        if (button.id == 2) {
            if (!accounts.isEmpty() && accInd != -1) {
                Account acc = accounts.get(accInd);
                mc.setSession(acc.session);
            }
        }
        if (button.id == 3) {
            addGuiVisible = true;
            directLogin = true;
            addButton.displayString = "login";
            buttonList.add(tokenLogin);
            buttonList.add(addButton);
        }
        if (button.id == 4) {
            token = !token;
            tokenLogin.displayString = "login type: " + (token ? "token" : "cracked");
        }
        if (button.id == 5) {
            addGuiVisible = false;
            buttonList.remove(tokenLogin);
            buttonList.remove(addButton);

            if (directLogin) {
                Session s;
                if (token) {
                    s = loginToken(input.getText());
                } else {
                    s = loginUsername(input.getText());
                }
                if (s == null) {
                    return;
                }
                mc.setSession(s);
            } else {
                Session s;
                if (token) {
                    s = loginToken(input.getText());
                } else {
                    s = loginUsername(input.getText());
                }
                if (s == null) {
                    return;
                }
                accounts.add(new Account(s));
            }
        }
    }

    public String[] getProfileInfo(String token) throws IOException {
        try (CloseableHttpClient client = HttpClients.createDefault()) {
            HttpGet request = new HttpGet("https://api.minecraftservices.com/minecraft/profile");
            request.setHeader("Authorization", "Bearer " + token);
            CloseableHttpResponse response = client.execute(request);
            String jsonString = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
            JsonObject jsonObject = new JsonParser().parse(jsonString).getAsJsonObject();
            String IGN = jsonObject.get("name").getAsString();
            String UUID = jsonObject.get("id").getAsString();
            return new String[] {IGN, UUID};
        }
    }

    private Session loginUsername(String username) {
        if (username.isEmpty()) {
            return null;
        }
        return new Session(username, username, "0", "mojang");
    }

    private Session loginToken(String token) {
        try {
            String[] info = getProfileInfo(token);
            return new Session(info[0], info[1], token, "mojang");
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);

        if (mouseButton == 0) {
            for (int i = 0; i < accounts.size(); i++) {
                if (mouseX >= 111 && mouseX <= 250 && mouseY >= i * 32 + 20 && mouseY <= i * 32 + 52) {
                    accInd = i;
                    return;
                }
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        if (selectedScreen != null) {
            selectedScreen.drawScreen(mouseX, mouseY, partialTicks);
        } else {
            drawRect(0, 0, this.width, this.height, 0xFF000000);
        }
        super.drawScreen(mouseX, mouseY, partialTicks);
        fontRendererObj.drawString(
                "username: " + mc.getSession().getUsername(),
                120, 10, 0xFFFFFFFF
        );
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            mc.getTextureManager().bindTexture(acc.info.getLocationSkin());
            GlStateManager.color(1, 1, 1, 1);
            drawModalRectWithCustomSizedTexture(112, i * 32 + 20, 32, 32, 32, 32, 256, 256);
            GL11.glPushMatrix();
            GL11.glScalef(2, 2, 2);
            drawString(fontRendererObj, acc.session.getUsername(), 73, i * 16 + 10, 0xFFFFFFFF);
            drawString(fontRendererObj, "type: " + (acc.session.getToken().equals("0") ? "cracked" : "token"),
                    73, i * 16 + 16, 0xFFFFFFFF);
            GL11.glPopMatrix();
            if (accInd == i) {
                int left = 111;
                int right = 400;
                int top = i * 32 + 20;
                int bottom = i * 32 + 52;
                drawHorizontalLine(left, right, top, 0xFFFFFFFF);
                drawHorizontalLine(left, right, bottom, 0xFFFFFFFF);
                drawVerticalLine(left, top, bottom, 0xFFFFFFFF);
                drawVerticalLine(right, top, bottom, 0xFFFFFFFF);
            }
        }
        if (addGuiVisible) {
            drawRectWithSmoothCorners(width / 2 - 60, height / 2 - 25, width / 2 + 60,
                    height / 2 + 40, 5, 0xFF1D1D1D);
            tokenLogin.drawButton(mc, mouseX, mouseY);
            addButton.drawButton(mc, mouseX, mouseY);
            input.drawTextBox();
        }
    }
}
