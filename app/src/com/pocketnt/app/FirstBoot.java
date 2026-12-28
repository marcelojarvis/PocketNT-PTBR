package com.pocketnt.app;

import android.util.Log;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/**
 * On the first desktop: WinRAR and a shortcut to Grok. The download is tried in the background and never holds the start;
 * without a network it is tried again the next time the desktop is there.
 */
final class FirstBoot {
    static final String WINRAR = "https://www.win-rar.com/fileadmin/winrar-versions/winrar/winrar-x64-730br.exe";
    static final String WINRAR_SHA256 = "24b966a6810e48d0d867b9bc1147c52020339eacfa121c087b1fdcb4a6e4bfbe";

    private static volatile boolean working;

    private FirstBoot() { }

    /** After the desktop is seen. Main thread; the work is on a thread of its own. */
    static void look(MainActivity a) {
        File root = a.session.kernel.root();
        if (working || !a.session.kernel.installed()) return;
        if (ready(root)) return;
        working = true;
        new Thread(() -> {
            try {
                File folder = SevenZip.folder(a, root);
                copy(a, R.raw.first, new File(folder, "first.cmd"));
                copy(a, R.raw.grok, new File(folder, "grok.ico"));
                String first = "";
                File installer = new File(folder, "winrar.exe");
                if (!winrar(root)) {
                    try {
                        if (!SevenZip.there(root))
                            first = SevenZip.first(a, root, (done, all) -> true);
                        Download.get(a, WINRAR, WINRAR_SHA256, installer, (done, all) -> true);
                    } catch (IOException e) {
                        Log.i(Kernel.TAG, "winrar: " + e);  // no network, or the file is not there: Grok still gets its shortcut
                    }
                }
                String run = first + "C:\\ProgramData\\PocketNT\\first.cmd";
                a.runOnUiThread(() -> {
                    if (!a.isDestroyed() && a.session.running()) a.launch(runLine(run));
                });
            } catch (IOException e) {
                Log.i(Kernel.TAG, "first boot: " + e);
            } finally {
                working = false;
            }
        }, "pocketnt-first").start();
    }

    private static boolean ready(File root) {
        return grok(root) && winrar(root);
    }

    private static boolean grok(File root) {
        return new File(root, "Users/user/Desktop/Grok.lnk").isFile();
    }

    private static boolean winrar(File root) {
        return new File(root, "Program Files/WinRAR/WinRAR.exe").isFile();
    }

    private static String runLine(String run) {
        return "C:\\Windows\\System32\\cmd.exe\t/c\t" + run;
    }

    private static void copy(MainActivity a, int raw, File to) throws IOException {
        try (InputStream in = a.getResources().openRawResource(raw)) {
            Files.copy(in, to.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
