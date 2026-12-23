package recordre;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.zip.GZIPOutputStream;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/** Records while you are in a world. One .rre file (gzipped text) per session. */
public final class Recorder {
    private static Writer out;
    private static long tick;
    private static boolean failed;

    public static void tick(Minecraft mc) {
        if (mc.level == null || mc.player == null) {
            stop();
            failed = false;
            return;
        }
        if (failed) return;
        try {
            if (out == null) start();
            for (Player p : mc.level.players()) {
                write("P\t" + p.getName().getString() + "\t" + (p == mc.player)
                        + "\t" + p.getX() + "\t" + p.getY() + "\t" + p.getZ()
                        + "\t" + p.getYRot() + "\t" + p.getXRot());
            }
            tick++;
        } catch (IOException e) {
            System.err.println("[RecordRE] " + e);
            stop();
            failed = true;
        }
    }

    public static void screen(String action, String name) {
        if (out == null) return;
        try {
            write("S\t" + action + "\t" + name);
        } catch (IOException e) {
            System.err.println("[RecordRE] " + e);
        }
    }

    private static void write(String line) throws IOException {
        out.write(tick + "\t" + line + "\n");
    }

    private static void start() throws IOException {
        Path dir = FabricLoader.getInstance().getGameDir().resolve("recordre");
        Files.createDirectories(dir);
        Path file = dir.resolve("session-" + System.currentTimeMillis() + ".rre");
        out = new BufferedWriter(new OutputStreamWriter(
                new GZIPOutputStream(Files.newOutputStream(file)), StandardCharsets.UTF_8));
        tick = 0;
    }

    public static void stop() {
        if (out == null) return;
        try {
            out.close();
        } catch (IOException e) {
            System.err.println("[RecordRE] " + e);
        }
        out = null;
    }
}
