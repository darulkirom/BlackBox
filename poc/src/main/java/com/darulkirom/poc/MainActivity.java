package com.darulkirom.poc;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import top.niunaijun.blackbox.BlackBoxCore;
import top.niunaijun.blackbox.entity.pm.InstallResult;

/**
 * Layar uji kelayakan: apakah TikTok Lite bisa diimpor dan dibuka
 * di dalam container (user 0)?
 */
public class MainActivity extends Activity {

    private static final String PKG = "com.zhiliaoapp.musically.go";
    private static final int USER_ID = 0;

    private TextView status;
    private EditText friendId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextSize(14f);
        status.setText("Siap. Urutan: 1) Impor, 2) Buka TikTok Lite, login, 3) Tes buka chat.");

        Button bImport = new Button(this);
        bImport.setText("1. Impor TikTok Lite dari HP");
        bImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doImport();
            }
        });

        Button bOpen = new Button(this);
        bOpen.setText("2. Buka TikTok Lite (di container)");
        bOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doOpen();
            }
        });

        friendId = new EditText(this);
        friendId.setHint("ID numerik teman (untuk tes buka chat)");
        friendId.setSingleLine(true);

        Button bChat = new Button(this);
        bChat.setText("3. Tes buka chat teman");
        bChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doChat();
            }
        });

        root.addView(bImport);
        root.addView(bOpen);
        root.addView(friendId);
        root.addView(bChat);
        root.addView(status);

        ScrollView sv = new ScrollView(this);
        sv.addView(root);
        setContentView(sv);
    }

    private void doImport() {
        try {
            InstallResult r = BlackBoxCore.get().installPackageAsUser(PKG, USER_ID);
            if (r.success) {
                status.setText("Impor berhasil: " + r.packageName);
            } else {
                status.setText("Impor GAGAL: " + r.msg);
            }
        } catch (Throwable t) {
            status.setText("Impor error: " + t);
        }
    }

    private void doOpen() {
        try {
            if (!BlackBoxCore.get().isInstalled(PKG, USER_ID)) {
                status.setText("Belum diimpor. Tekan tombol 1 dulu.");
                return;
            }
            boolean ok = BlackBoxCore.get().launchApk(PKG, USER_ID);
            status.setText(ok ? "Membuka TikTok Lite..." : "Gagal membuka: tidak ada activity peluncur");
        } catch (Throwable t) {
            status.setText("Buka error: " + t);
        }
    }

    private void doChat() {
        try {
            String id = friendId.getText().toString().trim();
            if (id.isEmpty()) {
                status.setText("Isi ID numerik teman dulu.");
                return;
            }
            Intent i = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.tiktok.com/messages?lang=id-ID&u=" + id));
            i.setPackage(PKG);
            BlackBoxCore.get().startActivity(i, USER_ID);
            status.setText("Mencoba membuka chat...");
        } catch (Throwable t) {
            status.setText("Chat error: " + t);
        }
    }
}
