package com.droidforge;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.*;
import android.view.View;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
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

    private final List<Button> buttons = new ArrayList<>();
    private final Button[] files = new Button[NAMES.length];
    private ProgressBar bar;
    private ScrollView logScroll;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().setStatusBarColor(0xFF0F1020);
        imports = new File(getFilesDir(), "imports");
        rootfs = new File(getFilesDir(), "rootfs");
        imports.mkdirs();
        LinearLayout page = column();
        page.setBackgroundColor(0xFF0F1020);
        page.setPadding(dp(14), dp(10), dp(14), dp(10));
        page.setFitsSystemWindows(true);
        page.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title = text("⚒ DroidForge\nابنِ تطبيقاتك على هاتفك", 20);
        title.setPadding(dp(18), dp(14), dp(18), dp(14));
        title.setBackground(shape(0xFF6C4DF6, 0xFF1FA2FF));
        page.addView(title);
        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setIndeterminate(true);
        bar.setVisibility(View.INVISIBLE);
        page.addView(bar);

        LinearLayout menu = column();
        menu.addView(text("📦 الملفات", 16));
        for (int i = 0; i < NAMES.length; i++) {
            final int code = i;
            files[i] = button(menu, "", 0xFF23254A, () -> startActivityForResult(
                    new Intent(Intent.ACTION_OPEN_DOCUMENT)
                            .addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"), code));
        }
        menu.addView(text("🚀 الإجراءات", 16));
        button(menu, "⚙ تجهيز البيئة", 0xFF6C4DF6, () -> task(() -> {
            if (!new File(rootfs, "usr/bin/bash").exists()) {
                rootfs.mkdirs();
                run(false, "/system/bin/tar", "-xzf", path("rootfs.tar.gz"),
                        "-C", rootfs.getPath(), "--exclude=dev/*");
            }
            Files.write(new File(rootfs, "etc/resolv.conf").toPath(),
                    "nameserver 8.8.8.8\n".getBytes());
            script("setup");
        }));
        button(menu, "🔨 بناء APK", 0xFF1F8F5F, () -> task(() -> script("build")));
        button(menu, "💾 حفظ APK", 0xFF1F6FB2, () -> {
            if (!new File(imports, "out.apk").exists()) { say("ابنِ التطبيق أولاً"); return; }
            startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT)
                    .setType("application/vnd.android.package-archive")
                    .putExtra(Intent.EXTRA_TITLE, "app-debug.apk"), EXPORT);
        });
        ScrollView top = new ScrollView(this);
        top.addView(menu);
        page.addView(top, new LinearLayout.LayoutParams(-1, 0, 3));

        log = text("", 12);
        log.setTypeface(Typeface.MONOSPACE);
        log.setTextDirection(View.TEXT_DIRECTION_LTR);
        log.setTextIsSelectable(true);
        logScroll = new ScrollView(this);
        logScroll.setBackground(shape(0xFF05060D, 0xFF05060D));
        logScroll.addView(log);
        page.addView(logScroll, new LinearLayout.LayoutParams(-1, 0, 2));
        Button copy = button(page, "📋 نسخ السجل", 0xFF23254A, () -> {
            ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("log", log.getText()));
            say("تم النسخ");
        });
        buttons.remove(copy);
        setContentView(page);
        refresh();
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private int dp(int v) { return Math.round(v * getResources().getDisplayMetrics().density); }

    private TextView text(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(0xFFF0F0FF);
        t.setPadding(dp(8), dp(8), dp(8), dp(4));
        return t;
    }

    private GradientDrawable shape(int from, int to) {
        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, new int[]{from, to});
        d.setCornerRadius(dp(16));
        return d;
    }

    private Button button(LinearLayout box, String label, int color, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(0xFFFFFFFF);
        b.setBackground(shape(color, color));
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(48));
        p.setMargins(0, dp(4), 0, dp(4));
        box.addView(b, p);
        buttons.add(b);
        return b;
    }

    private void refresh() {
        for (int i = 0; i < NAMES.length; i++)
            files[i].setText((new File(imports, NAMES[i]).exists() ? "✅ " : "➕ ") + NAMES[i]);
    }

    private void working(boolean on) {
        busy = on;
        bar.setVisibility(on ? View.VISIBLE : View.INVISIBLE);
        for (Button b : buttons) { b.setEnabled(!on); b.setAlpha(on ? 0.5f : 1f); }
        refresh();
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
                    File part = new File(imports, "part.tmp");
                    Files.copy(in, part.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    Files.move(part.toPath(), new File(imports, NAMES[code]).toPath(),
                            StandardCopyOption.REPLACE_EXISTING);
                }
            }
        });
    }

    interface Job { void go() throws Exception; }

    private void task(Job job) {
        if (busy) return;
        working(true);
        say("Working...");
        new Thread(() -> {
            try { job.go(); say("Done"); }
            catch (Exception e) { say("ERROR: " + e); }
            runOnUiThread(() -> working(false));
        }).start();
    }

    private void say(String s) {
        runOnUiThread(() -> {
            if (log.length() > 30000) log.setText("");
            log.append(s + "\n");
            logScroll.post(() -> logScroll.fullScroll(View.FOCUS_DOWN));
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
