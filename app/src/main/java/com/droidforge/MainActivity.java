package com.droidforge;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final String[] NAMES = {"rootfs.tar.gz", "jdk.tar.gz", "gradle.zip",
            "platform.zip", "build-tools.zip", "arm-tools.zip", "project.zip"};
    private static final int EXPORT = 100;
    private TextView log;
    private File imports, rootfs;
    private volatile boolean busy;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        imports = new File(getFilesDir(), "imports");
        rootfs = new File(getFilesDir(), "rootfs");
        imports.mkdirs();
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setFitsSystemWindows(true);
        for (int i = 0; i < NAMES.length; i++) {
            final int code = i;
            button(box, "Import " + NAMES[i], () -> startActivityForResult(
                    new Intent(Intent.ACTION_OPEN_DOCUMENT)
                            .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), code));
        }
        button(box, "1. Set up environment", () -> task(() -> {
            if (!new File(rootfs, "usr").exists()) {
                rootfs.mkdirs();
                run(false, "/system/bin/tar", "-xzf", path("rootfs.tar.gz"),
                        "-C", rootfs.getPath());
            }
            Files.write(new File(rootfs, "etc/resolv.conf").toPath(),
                    "nameserver 8.8.8.8\n".getBytes());
            script("setup");
        }));
        button(box, "2. Build APK", () -> task(() -> script("build")));
        button(box, "3. Save APK", () -> startActivityForResult(
                new Intent(Intent.ACTION_CREATE_DOCUMENT)
                        .setType("application/vnd.android.package-archive")
                        .putExtra(Intent.EXTRA_TITLE, "app-debug.apk"), EXPORT));
        log = new TextView(this);
        log.setTextIsSelectable(true);
        box.addView(log);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    private void button(LinearLayout box, String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(v -> action.run());
        box.addView(b);
    }

    @Override protected void onActivityResult(int code, int result, Intent data) {
        if (result != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        task(() -> {
            if (code == EXPORT) {
                try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                    Files.copy(new File(imports, "out.apk").toPath(), out);
                }
            } else {
                try (InputStream in = getContentResolver().openInputStream(uri)) {
                    Files.copy(in, new File(imports, NAMES[code]).toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                }
            }
        });
    }

    interface Job { void go() throws Exception; }

    private void task(Job job) {
        if (busy) { say("Busy, please wait"); return; }
        busy = true;
        say("Working...");
        new Thread(() -> {
            try { job.go(); say("Done"); }
            catch (Exception e) { say("ERROR: " + e); }
            busy = false;
        }).start();
    }

    private void say(String s) {
        runOnUiThread(() -> {
            if (log.length() > 30000) log.setText("");
            log.append(s + "\n");
        });
    }

    private String path(String name) { return new File(imports, name).getPath(); }

    private void script(String mode) throws Exception {
        try (InputStream in = getAssets().open("env.sh")) {
            Files.copy(in, new File(imports, "env.sh").toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
        }
        run(true, "/bin/bash", "/imports/env.sh", mode);
    }

    private void run(boolean inside, String... command) throws Exception {
        String libs = getApplicationInfo().nativeLibraryDir;
        List<String> c = new ArrayList<>(Arrays.asList(libs + "/libproot.so", "--link2symlink"));
        if (inside) c.addAll(Arrays.asList("-0", "-r", rootfs.getPath(), "-b", "/dev",
                "-b", "/proc", "-b", "/sys", "-b", imports.getPath() + ":/imports",
                "-w", "/root"));
        c.addAll(Arrays.asList(command));
        ProcessBuilder pb = new ProcessBuilder(c).redirectErrorStream(true);
        Map<String, String> env = pb.environment();
        env.put("PROOT_LOADER", libs + "/libloader.so");
        env.put("PROOT_TMP_DIR", getCacheDir().getPath());
        if (inside) {
            env.remove("LD_PRELOAD");
            env.put("HOME", "/root");
            env.put("TMPDIR", "/tmp");
            env.put("PATH", "/usr/sbin:/usr/bin:/sbin:/bin");
        }
        Process p = pb.start();
        try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
            String line;
            while ((line = r.readLine()) != null) say(line);
        }
        int exit = p.waitFor();
        if (exit != 0) throw new IOException("exit code " + exit);
    }
}
