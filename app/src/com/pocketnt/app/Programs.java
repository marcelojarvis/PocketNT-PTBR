package com.pocketnt.app;

import android.app.AlertDialog;
import android.app.ProgressDialog;

import java.io.File;
import java.io.IOException;

/**
 * Programs that are known to work, installed with one tap. Each comes from its maker's own site; res/raw/get.cmd then
 * installs it inside Windows, in a window the user sees.
 */
final class Programs {
    private static final class Program {
        final String id, name, address, file, exe, sha256;
        final int what;
        final int mb, needs;  // the download, and the space installing takes

        Program(String id, String name, int what, String file, String exe, int mb, int needs, String sha256, String address) {
            this.id = id;
            this.name = name;
            this.what = what;
            this.file = file;
            this.exe = exe;
            this.mb = mb;
            this.needs = needs;
            this.sha256 = sha256;
            this.address = address;
        }
    }

    private static final Program SEVEN_ZIP = new Program("7zip", "7-Zip", R.string.program_archives, SevenZip.FILE, SevenZip.EXE,
            2, 10, SevenZip.SHA256, SevenZip.ADDRESS);

    private static final Program[] ALL = {
        new Program("chrome", "Google Chrome", R.string.program_browser, "chrome.msi", "Google/Chrome/Application/chrome.exe",
                171, 1500, null, "https://dl.google.com/dl/chrome/install/googlechromestandaloneenterprise_arm64.msi"),  // the newest: always another one
        new Program("vlc", "VLC", R.string.program_video, "vlc.7z", "VideoLAN/VLC/vlc.exe",
                34, 350, "4c448ca4995bafc4954a4c929bc7dad756eb0a234afc9d58946ad05b8fe51389", "https://download.videolan.org/pub/videolan/vlc/3.0.24/winarm64/vlc-3.0.24-winarm64.7z"),
        new Program("notepadpp", "Notepad++", R.string.program_text, "notepadpp.zip", "Notepad++/notepad++.exe",
                8, 60, "de0c5d1f15ccbdeac05421e1c282cb3d7e2da97bac674efa576d8ace04a5f20b", "https://github.com/notepad-plus-plus/notepad-plus-plus/releases/download/v8.9.9.1/npp.8.9.9.1.portable.arm64.zip"),
        SEVEN_ZIP,
        new Program("winrar", "WinRAR", R.string.program_archives, "winrar.exe", "WinRAR/WinRAR.exe",
                6, 40, "24b966a6810e48d0d867b9bc1147c52020339eacfa121c087b1fdcb4a6e4bfbe", "https://www.win-rar.com/fileadmin/winrar-versions/winrar/winrar-x64-730br.exe"),
    };

    private final PanelActivity a;
    private final File root;
    private volatile boolean cancelled;

    private Programs(PanelActivity a, File root) {
        this.a = a;
        this.root = root;
    }

    static void show(MainActivity a, File root) {
        new Programs(a, root).show();
    }

    /** The programs in a 32-bit installer. 7-Zip takes them out, and is asked for if it is not there. */
    static void unpack(PanelActivity a, File root, String installer) {
        Programs all = new Programs(a, root);
        Runnable go = () -> a.launch("pntshell.exe\tunpack\t" + installer);
        if (SevenZip.there(root)) go.run();
        else all.ask(SEVEN_ZIP, go);  // the shell installs what was downloaded (shell/files.cpp)
    }

    private boolean has(Program p) {
        return new File(root, "Program Files/" + p.exe).isFile();
    }

    private void show() {
        CharSequence[] names = new CharSequence[ALL.length];
        for (int i = 0; i < ALL.length; i++)
            names[i] = MainActivity.twoLines(a.getString(ALL[i].what),
                    ALL[i].name + " \u00b7 " + (has(ALL[i]) ? a.getString(R.string.program_there) : a.getString(R.string.program_size, ALL[i].mb)));
        new AlertDialog.Builder(a).setTitle(R.string.bar_programs).setItems(names, (d, i) -> ask(ALL[i], null))
                .setNegativeButton(R.string.close, null).show();
    }

    private void ask(Program p, Runnable then) {
        String from = p.address.split("/")[2];
        new AlertDialog.Builder(a).setTitle(p.name).setMessage(a.getString(R.string.program_about, from, p.mb, p.needs))
                .setPositiveButton(has(p) ? R.string.program_again : R.string.program_get, (d, w) -> get(p, then))
                .setNegativeButton(R.string.cancel, null).show();
    }

    @SuppressWarnings("deprecation")
    private void get(Program p, Runnable then) {
        if (root.getUsableSpace() < (p.needs + p.mb) * 1_000_000L) {
            fail(p, a.getString(R.string.program_space, p.needs + p.mb));
            return;
        }
        ProgressDialog shown = new ProgressDialog(a);
        shown.setTitle(p.name);
        shown.setMessage(a.getString(R.string.program_loading));
        shown.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        shown.setMax(p.mb);
        shown.setProgressNumberFormat("%1d / %2d MB");
        shown.setCancelable(false);
        shown.setButton(AlertDialog.BUTTON_NEGATIVE, a.getString(R.string.cancel), (d, w) -> cancelled = true);
        shown.show();
        new Thread(() -> {
            String wrong = null, line = null;
            try {
                File to = new File(SevenZip.folder(a, root), p.file);
                String first = p == SEVEN_ZIP ? "" : SevenZip.first(a, root, (done, all) -> !cancelled);
                Download.get(a, p.address, p.sha256, to, (done, all) -> {
                    if (all > 0) shown.setMax((int) (all >> 20));
                    shown.setProgress((int) (done >> 20));
                    return !cancelled;
                });
                line = first + SevenZip.install(p.id);
            } catch (IOException e) {
                wrong = String.valueOf(e.getMessage());
            }
            String why = wrong, run = line;
            a.runOnUiThread(() -> {
                if (a.isDestroyed()) return;
                shown.dismiss();
                if (cancelled) return;
                if (why != null) {
                    fail(p, why);
                    return;
                }
                if (then != null) then.run();
                else a.launch("C:\\Windows\\System32\\cmd.exe\t/c\t" + run);
            });
        }, "pocketnt-program").start();
    }

    private void fail(Program p, String why) {
        new AlertDialog.Builder(a).setTitle(a.getString(R.string.program_failed, p.name)).setMessage(why)
                .setPositiveButton(R.string.close, null).show();
    }
}
