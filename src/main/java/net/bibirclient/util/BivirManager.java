package net.bibirclient.util;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BivirManager {
    private static List<String> bivirs = new ArrayList<>();
    public static void addBivir(String name) {
        bivirs.add(name);
    }
    public static void removeBivir(String name) {
        bivirs.remove(name);
    }
    public static boolean isBivir(String name) {
        return bivirs.contains(name);
    }
    public static List<String> getBivirList() {
        return bivirs;
    }
    public static void load(File file) {
        if (!file.exists()) {
            return;
        }

        bivirs = new ArrayList<>();
        try(BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isEmpty()) {
                    bivirs.add(line);
                }
            }
        } catch (IOException ignored) {}
    }
    public static void save(File file) {
        try {
            boolean success1, success2;
            success1 = file.delete();
            success2 = file.createNewFile();

            if (!success1 || !success2) {
                throw new IOException("failed to save config file");
            }

            BufferedWriter bw = new BufferedWriter(new FileWriter(file));
            for (String bivir : bivirs) {
                bw.write(bivir + "\n");
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("couldn't save bivirs file");
            ChatUtil.addChatMessage("&4[e] &fcouldn't save bivirs file", true);
        }


    }
}
