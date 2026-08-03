package net.bibirclient.module;

import lombok.Getter;
import net.bibirclient.BibirClient;
import net.bibirclient.moduleSettings.settings.Setting;
import net.bibirclient.moduleSettings.settings.impl.basic.*;
import net.bibirclient.moduleSettings.settings.impl.complex.ListSetting;
import net.bibirclient.util.ChatUtil;
import org.reflections.Reflections;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Getter
public class ModuleManager {
    private final HashMap<Class<? extends Module>, Module> modules;

    public ModuleManager() {
        this.modules = new HashMap<>();
        register();
    }

    public HashMap<Class<? extends Module>, Module> getModules() {
        return modules;
    }
    public final Module getModule(Class<? extends Module> mod) {
        return modules.get(mod);
    }
    public final void register() {
        final Reflections refl = new Reflections("net.bibirclient.module.impl");
        final Set<Class<? extends Module>> classes = refl.getSubTypesOf(Module.class);

        for (Class<? extends Module> m : classes) {
            try {
                final Module feat = m.newInstance();
                modules.put(m, feat);
            } catch (InstantiationException | IllegalAccessException e) {
                // ignore
                System.out.println("exception occurred while starting " + BibirClient.INSTANCE.getName());
            }
        }
    }
    public final void registerModule(Module m) {
        modules.put(m.getClass(), m);
    }
    public final void unregister (Module... modules) {
        for (Module m : modules) {
            this.modules.remove(m.getClass());
        }
    }
    public void loadConfig(File configFile) {
        if (!configFile.exists()) {
            return;
        }

        HashMap<String, Module> modulesByName = new HashMap<>();
        for (Module m : modules.values()) {
            modulesByName.put(m.getName(), m);
        }

        try(BufferedReader br = new BufferedReader(new FileReader(configFile))) {
            String line = br.readLine();
            while (line != null) {
                String[] line1 = line.split(" ");

                if (line1.length != 3) {
                    ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                    line = br.readLine();
                    continue;
                }

                Module module = modulesByName.get(line1[0]);
                if (module == null) {
                    ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                    line = br.readLine();
                    continue;
                }
                if (line1[1].equals("isEnabled")) {
                    if (line1[2].equals("true")) {
                        module.toggled = true;
                    }
                    else if (line1[2].equals("false")) {
                        module.toggled = false;
                    }
                    line = br.readLine();
                    continue;
                }

                String[] settingPath = line1[1].split("\\.");
                String value = line1[2];

                if (settingPath.length == 1) {
                    Setting s = module.settings.get().get(settingPath[0]);
                    if (s == null) {
                        ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                        line = br.readLine();
                        continue;
                    }
                    boolean suc = s.fromString(value);
                    if (!suc) {
                        ChatUtil.addChatMessage("&4[e] &fInvalid value in config: " + value, true);
                    } else {
                        module.onSettingChanged();
                    }
                } else {
                    CategorySetting catIn = (CategorySetting) module.settings.get().get(settingPath[0]);
                    if (catIn == null) {
                        ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                        line = br.readLine();
                        continue;
                    }
                    for (int i = 1; i < settingPath.length; i++) {
                        if (i != settingPath.length - 1) {
                            CategorySetting newCat = (CategorySetting) catIn.get().get(settingPath[i]);
                            if (newCat == null) {
                                if (catIn instanceof ListSetting) {
                                    try {
                                        ((ListSetting) catIn).add(Integer.parseInt(settingPath[i]));
                                        newCat = (CategorySetting) catIn.get().get(settingPath[i]);
                                    } catch (Exception e) {
                                        ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                                        break;
                                    }
                                } else {
                                    ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                                    break;
                                }
                            }
                            catIn = newCat;
                        }
                        else {
                            Setting s = catIn.get().get(settingPath[i]);
                            if (s == null) {
                                ChatUtil.addChatMessage("&4[e] &fInvalid line in config: " + line, true);
                                break;
                            }
                            boolean suc = s.fromString(value);
                            if (!suc) {
                                ChatUtil.addChatMessage("&4[e] &fInvalid value in config: " + value, true);
                            } else {
                                module.onSettingChanged();
                            }
                        }
                    }
                }

                line = br.readLine();
            }
        } catch(IOException e) {
            // ignore it because it is handled in the if-check above
        }

        for (Module m : modules.values()) {
            m.onSettingChanged();
            m.onConfigLoad();
            if (m.isToggled()) {
                m.onEnable();
            } else {
                m.onDisable();
            }
        }
    }
    private String saveCategory(String moduleName, String path, CategorySetting cat) {
        StringBuilder value = new StringBuilder();
        for (Map.Entry<String, Setting> entry : cat.get().entrySet()) {
            String settingName = entry.getKey();
            Setting setting = entry.getValue();

            if (setting instanceof CategorySetting) {
                String catPath = path + "." + settingName;
                value.append(
                        saveCategory(
                            moduleName,
                            catPath,
                            (CategorySetting) setting
                ));
            }
            else {
                String sPath = path + "." + settingName;
                value.append(moduleName).append(" ").append(sPath).append(" ").append(setting.toString()).append("\n");
            }
        }

        return value.toString();
    }
    public void saveConfig(File configFile) {
        try {
            boolean success1, success2;
            success1 = configFile.delete();
            success2 = configFile.createNewFile();

            if (!success1 || !success2) {
                throw new IOException("failed to save config file");
            }
        } catch (IOException e) {
            System.out.println("couldn't save config file");
            ChatUtil.addChatMessage("&4[e] &fcouldn't save config file", true);
        }

        StringBuilder config = new StringBuilder();
        for (Module m : modules.values()) {
            config
                    .append(m.getName())
                    .append(" ")
                    .append("isEnabled")
                    .append(" ")
                    .append(m.isToggled())
                    .append("\n");
            for (Map.Entry<String, Setting> entry : m.settings.get().entrySet()) {
                String settingName = entry.getKey();
                Setting setting = entry.getValue();

                if (setting instanceof CategorySetting) {
                    config.append(saveCategory(m.getName(), settingName, (CategorySetting) setting));
                }
                else {
                    config
                            .append(m.getName())
                            .append(" ")
                            .append(settingName)
                            .append(" ")
                            .append(setting.toString())
                            .append("\n");
                }
            }
        }

        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(configFile));
            bw.write(config.toString());
            bw.close();
        } catch (IOException e) {
            System.out.println("couldn't save config file");
            ChatUtil.addChatMessage("&4[e] &fcouldn't save config file", true);
        }
    }
    public void saveBinds(File bindsFile) {
        try {
            boolean success1, success2;
            success1 = bindsFile.delete();
            success2 = bindsFile.createNewFile();

            if (!success1 || !success2) {
                throw new IOException("failed to save config file");
            }
        } catch (IOException e) {
            System.out.println("couldn't save binds file");
        }

        StringBuilder binds = new StringBuilder();
        for (Module m : modules.values()) {
            binds.append(m.getName()).append(" ").append(m.getKey()).append("\n");
        }

        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(bindsFile));
            bw.write(binds.toString());
            bw.close();
        } catch (IOException e) {
            System.out.println("couldn't save binds file");
        }
    }
    public void loadBinds(File bindsFile) {
        if (!bindsFile.exists()) {
            return;
        }

        HashMap<String, Module> modulesByName = new HashMap<>();
        for (Module m : modules.values()) {
            modulesByName.put(m.getName(), m);
        }

        try(BufferedReader br = new BufferedReader(new FileReader(bindsFile))) {
            String line = br.readLine();
            while (line != null) {
                String[] line1 = line.split(" ");

                if (line1.length != 2) {
                    ChatUtil.addChatMessage("&4[e] &fInvalid line in binds file: " + line, true);
                    line = br.readLine();
                    continue;
                }

                Module module = modulesByName.get(line1[0]);
                if (module == null) {
                    ChatUtil.addChatMessage("&4[e] &fInvalid line in binds file: " + line, true);
                    line = br.readLine();
                    continue;
                }

                int key = Integer.parseInt(line1[1]);
                module.setKey(key);

                line = br.readLine();
            }
        } catch(IOException e) {
            // ignore it because it is handled in the if-check above
        }
    }
}
