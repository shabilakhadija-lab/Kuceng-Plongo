package id.kucing.oren;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.widget.TextView;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.Button;
import android.widget.Toast;
import android.graphics.drawable.GradientDrawable;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/** Kucing melayang di atas home screen (dan aplikasi lain). */
public class PetService extends Service {
    static final String USIR = "usir", MAIN = "main";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Cat cat = new Cat();
    private final Runnable loop = this::frame;
    private WindowManager wm;
    private View kucing, mainan, balon;
    private WindowManager.LayoutParams posKucing, posMainan, posBalon;
    private String isiBalon;
    private long last;
    private Suara suara;
    static PetService hidup;

    private static boolean tersembunyi;
    /** Selama "Kejar jariku" menyala, lapisan tembus pandang menangkap gerakan jari. */
    private View lapisan, selesai;
    private long sentuhTerakhir;
    private boolean dariLuarKucing;

    private void mulaiIkut() {
        if (lapisan != null) return;
        lapisan = new View(this);
        lapisan.setBackgroundColor(0x14000000);
        lapisan.setOnTouchListener((v, e) -> {
            jari(e);
            return true;
        });
        WindowManager.LayoutParams penuh = jendela();
        penuh.width = WindowManager.LayoutParams.MATCH_PARENT;
        penuh.height = WindowManager.LayoutParams.MATCH_PARENT;
        wm.addView(lapisan, penuh);

        Button tombol = new Button(this);
        tombol.setText("Selesai main jari");
        tombol.setOnClickListener(v -> akhiriIkut());
        WindowManager.LayoutParams atas = jendela();
        atas.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        atas.width = WindowManager.LayoutParams.WRAP_CONTENT;
        atas.height = WindowManager.LayoutParams.WRAP_CONTENT;
        atas.y = (int) (48 * getResources().getDisplayMetrics().density);
        selesai = tombol;
        wm.addView(selesai, atas);

        // kucing harus tetap berada di atas lapisan
        wm.removeView(kucing);
        wm.addView(kucing, posKucing);
        sentuhTerakhir = SystemClock.uptimeMillis();
    }

    private void jari(MotionEvent e) {
        sentuhTerakhir = SystemClock.uptimeMillis();
        int aksi = e.getAction();
        if (aksi == MotionEvent.ACTION_DOWN) cat.ikutJari(e.getRawX(), e.getRawY(), true);
        else if (aksi == MotionEvent.ACTION_MOVE) cat.ikutJari(e.getRawX(), e.getRawY(), false);
        else cat.jariLepas();
    }

    private void akhiriIkut() {
        if (lapisan == null) return;
        wm.removeView(lapisan);
        wm.removeView(selesai);
        lapisan = null;
        selesai = null;
        cat.jariLepas();
    }

    /** Disembunyikan sementara selama mini game. */
    static void tampak(boolean ya) {
        tersembunyi = !ya;
        if (hidup == null) return;
        hidup.tutupMenu();
        if (!ya) hidup.akhiriIkut();
        int v = ya ? View.VISIBLE : View.GONE;
        if (hidup.kucing != null) hidup.kucing.setVisibility(v);
        if (hidup.mainan != null) hidup.mainan.setVisibility(v);
        if (hidup.balon != null) hidup.balon.setVisibility(v);
    }

    static void ketik(char huruf, String teks) {
        if (hidup != null && hidup.kucing != null) hidup.cat.ketik(huruf, teks);
    }
    private View menu;
    private final Runnable tekanLama = () -> {
        if (cat.tahan()) bukaMenu();
    };

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        String perintah = i == null ? null : i.getAction();
        jadiForeground();
        if (USIR.equals(perintah) || !Settings.canDrawOverlays(this)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (kucing == null) muncul();
        if (MAIN.equals(perintah)) cat.throwBall(cat.w * (cat.x < cat.w / 2 ? 0.8f : 0.2f), cat.y);
        return START_STICKY;
    }

    private void jadiForeground() {
        NotificationManager nm = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        nm.createNotificationChannel(new NotificationChannel("pet", "Kucing", NotificationManager.IMPORTANCE_LOW));
        PendingIntent usir = PendingIntent.getService(this, 1,
                new Intent(this, PetService.class).setAction(USIR), PendingIntent.FLAG_IMMUTABLE);
        PendingIntent buka = PendingIntent.getActivity(this, 2,
                new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification n = new Notification.Builder(this, "pet")
                .setSmallIcon(R.drawable.ikon)
                .setContentTitle("Kucing lagi main di layar")
                .setContentText("Tekan lama kucingnya untuk menu")
                .setContentIntent(buka)
                .addAction(new Notification.Action.Builder(null, "Sembunyikan", usir).build())
                .build();
        if (Build.VERSION.SDK_INT >= 34) {
            startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(1, n);
        }
    }

    private void muncul() {
        Simpan.muat(this);
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        cat.bebas = true;
        ukur();
        suara = new Suara(this);
        hidup = this;
        if (KetikService.pernahDipakai(this) && KetikService.status(this) == KetikService.MATI) {
            Toast.makeText(this, "Ikut mengetik sedang mati. Buka aplikasi Kucing Oren untuk menyalakannya lagi.",
                    Toast.LENGTH_LONG).show();
        }

        kucing = new View(this) {
            @Override
            protected void onDraw(Canvas c) {
                c.translate(-posKucing.x, -posKucing.y);
                cat.draw(c);
            }
        };
        kucing.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                dariLuarKucing = !cat.isOnCat(e.getRawX(), e.getRawY());
                if (dariLuarKucing) {
                    if (lapisan != null) jari(e);
                    return true;
                }
                tutupMenu();
                cat.sentuh(e.getRawX(), e.getRawY());
                handler.postDelayed(tekanLama, 550);
            } else if (dariLuarKucing) {
                if (lapisan != null) jari(e);
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                cat.geserJari(e.getRawX(), e.getRawY());
            } else {
                handler.removeCallbacks(tekanLama);
                cat.lepas();
            }
            return true;
        });
        posKucing = jendela();
        taruhKucing();
        wm.addView(kucing, posKucing);
        last = SystemClock.uptimeMillis();
        frame();
    }

    private void ukur() {
        DisplayMetrics m = getResources().getDisplayMetrics();
        cat.resize(m.widthPixels, m.heightPixels, Math.min(m.widthPixels, m.heightPixels) / 2200f);
    }

    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        ukur();
    }

    private WindowManager.LayoutParams jendela() {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(1, 1,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.LEFT;
        return p;
    }

    private void taruhKucing() {
        boolean tengkar = cat.state == Cat.BERTENGKAR; // dua kucing butuh jendela lebih lebar
        posKucing.width = (int) ((tengkar ? 1120 : 560) * cat.s);
        // saat digendong butuh ruang lebih tinggi
        float atas = cat.state == Cat.ANGKAT || cat.state == Cat.JATUH ? 660 : 560;
        posKucing.height = (int) ((atas + 140) * cat.s);
        posKucing.x = (int) (cat.x - (tengkar ? 300 : 280) * cat.s);
        posKucing.y = (int) (cat.y - atas * cat.s);
    }

    private void taruhMainan() {
        int lebar = 220, tinggi = 140;
        if (Cat.mainan == 2) { // tongkat bulu
            lebar = 300;
            tinggi = 340;
        } else if (Cat.mainan == 3) { // ikan butuh ruang untuk melompat
            tinggi = 290;
        } else if (Cat.mainan == 6) {
            tinggi = 160;
        }
        posMainan.width = (int) (lebar * cat.s);
        posMainan.height = (int) (tinggi * cat.s);
        posMainan.x = (int) (cat.ballX - (Cat.mainan == 2 ? 110 : 110) * cat.s);
        posMainan.y = (int) (cat.ballY - posMainan.height + 20 * cat.s);
    }

    /** Balon lawakan: jendela sendiri yang tidak menghalangi sentuhan. */
    private void urusBalon() {
        String ucapan = cat.ucapan();
        if (ucapan == null) {
            if (balon != null) wm.removeView(balon);
            balon = null;
            return;
        }
        DisplayMetrics m = getResources().getDisplayMetrics();
        final float huruf = 15 * m.scaledDensity;
        final int lebar = (int) Math.min(m.widthPixels * 0.85f, 290 * m.density);
        boolean baru = balon == null;
        boolean berubah = baru || !ucapan.equals(isiBalon);
        isiBalon = ucapan;
        if (baru) {
            balon = new View(this) {
                @Override
                protected void onDraw(Canvas c) {
                    cat.balon(c, isiBalon, 0, 0, lebar, huruf);
                }
            };
            posBalon = jendela();
            posBalon.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
            posBalon.alpha = 0.8f; // syarat Android 12+ agar sentuhan tembus
        }
        if (berubah) {
            posBalon.width = lebar;
            posBalon.height = (int) Math.ceil(cat.balon(null, ucapan, 0, 0, lebar, huruf));
            balon.invalidate();
        }
        posBalon.x = (int) Math.max(0, Math.min(m.widthPixels - lebar, cat.x - lebar / 2f));
        float atas = cat.y - 520 * cat.s - posBalon.height;
        posBalon.y = (int) (atas < 0 ? cat.y + 90 * cat.s : atas);
        if (baru) wm.addView(balon, posBalon);
        else wm.updateViewLayout(balon, posBalon);
    }

    private void urusMainan() {
        if (cat.ball && mainan == null) {
            mainan = new View(this) {
                @Override
                protected void onDraw(Canvas c) {
                    c.translate(-posMainan.x, -posMainan.y);
                    cat.gambarMainan(c);
                }
            };
            mainan.setOnTouchListener((v, e) -> {
                if (e.getAction() == MotionEvent.ACTION_MOVE) cat.dragToy(e.getRawX(), e.getRawY());
                return true;
            });
            posMainan = jendela();
            taruhMainan();
            wm.addView(mainan, posMainan);
        } else if (cat.ball) {
            taruhMainan();
            wm.updateViewLayout(mainan, posMainan);
            mainan.invalidate();
        } else if (mainan != null) {
            wm.removeView(mainan);
            mainan = null;
        }
    }

    // ---- menu tekan lama ----
    private void bukaMenu() {
        tampil(Cat.JENIS[Cat.jenis] + " - " + Cat.BERAT[Cat.level()]
                + " (makan " + Math.round(Cat.LEMAK[Cat.jenis]) + "x)", new String[]{"Beri makan", "Olahraga",
                "Mainan", "Ganti baju", "Ganti kucing", "Tidur dulu", Suara.nyala ? "Suara: nyala" : "Suara: mati", "Bertengkar", "Mini game", "Kejar jariku", "Sembunyikan kucing"}, nomor -> {
            if (nomor == 0) {
                tampil("Beri makan", Cat.MAKANAN, n -> {
                    tutupMenu();
                    cat.makan(n);
                });
            } else if (nomor == 1) {
                tutupMenu();
                cat.olahraga();
            } else if (nomor == 2) {
                daftar("Kotak mainan", "mainan", Cat.MAINAN);
            } else if (nomor == 3) {
                lemari();
            } else if (nomor == 4) {
                daftar("Pilih kucing", "jenis", Cat.JENIS);
            } else if (nomor == 5) {
                tutupMenu();
                cat.tidur();
            } else if (nomor == 6) {
                Simpan.suara(this, !Suara.nyala);
                tutupMenu();
                cat.pet();
            } else if (nomor == 7) {
                tutupMenu();
                cat.bertengkar();
            } else if (nomor == 8) {
                tutupMenu();
                startActivity(new Intent(this, GameActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } else if (nomor == 9) {
                tutupMenu();
                mulaiIkut();
            } else {
                stopSelf();
            }
        });
    }

    private void lemari() {
        tampil("Lemari " + Cat.JENIS[Cat.jenis], Cat.KATEGORI, k -> {
            if (k == 0) pakai(0);
            else tampil(Cat.KATEGORI[k], Cat.namaBaju(k), n -> pakai(Cat.ISI[k][n]));
        });
    }

    private void pakai(int nomor) {
        Simpan.pilih(this, "baju", nomor);
        tutupMenu();
        cat.pet();
    }

    private void daftar(String judul, String kunci, String[] isi) {
        tampil(judul, isi, nomor -> {
            Simpan.pilih(this, kunci, nomor);
            tutupMenu();
            if (kunci.equals("mainan")) cat.throwBall(cat.w * (cat.x < cat.w / 2 ? 0.8f : 0.2f), cat.y);
            else cat.pet();
        });
    }

    private interface Pilihan {
        void pilih(int nomor);
    }

    private void tampil(String judul, String[] isi, Pilihan aksi) {
        tutupMenu();
        float dp = getResources().getDisplayMetrics().density;
        LinearLayout kotak = new LinearLayout(this);
        kotak.setOrientation(LinearLayout.VERTICAL);
        kotak.setPadding((int) (16 * dp), (int) (12 * dp), (int) (16 * dp), (int) (12 * dp));
        GradientDrawable latar = new GradientDrawable();
        latar.setColor(0xF5FFF8EC);
        latar.setCornerRadius(24 * dp);
        kotak.setBackground(latar);

        TextView atas = new TextView(this);
        atas.setText(judul);
        atas.setTextSize(20);
        atas.setTextColor(0xFF5A3A14);
        atas.setGravity(Gravity.CENTER);
        kotak.addView(atas);

        LinearLayout tombol = new LinearLayout(this);
        tombol.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < isi.length; i++) {
            final int nomor = i;
            Button b = new Button(this);
            b.setText(isi[i]);
            b.setOnClickListener(v -> aksi.pilih(nomor));
            tombol.addView(b);
        }
        ScrollView gulung = new ScrollView(this);
        gulung.addView(tombol);
        kotak.addView(gulung, new LinearLayout.LayoutParams(-1, 0, 1));
        Button tutup = new Button(this);
        tutup.setText("Tutup");
        tutup.setOnClickListener(v -> tutupMenu());
        kotak.addView(tutup);

        DisplayMetrics m = getResources().getDisplayMetrics();
        WindowManager.LayoutParams pos = jendela();
        pos.gravity = Gravity.CENTER;
        pos.width = (int) Math.min(320 * dp, m.widthPixels * 0.9f);
        pos.height = (int) Math.min((150 + isi.length * 52) * dp, m.heightPixels * 0.8f);
        menu = kotak;
        wm.addView(menu, pos);
    }

    private void tutupMenu() {
        if (menu != null) wm.removeView(menu);
        menu = null;
    }

    private void frame() {
        handler.removeCallbacks(loop);
        long now = SystemClock.uptimeMillis();
        boolean nyala = ((PowerManager) getSystemService(Context.POWER_SERVICE)).isInteractive();
        if (nyala && !tersembunyi) {
            cat.update(Math.min(0.1f, (now - last) / 1000f));
            taruhKucing();
            wm.updateViewLayout(kucing, posKucing);
            kucing.invalidate();
            Simpan.berat(this);
            urusMainan();
            urusBalon();
            suara.urus(cat);
            // mati sendiri supaya layar tidak terkunci kalau lupa
            if (lapisan != null && now - sentuhTerakhir > 20000) akhiriIkut();
        }
        last = now;
        // layar mati: istirahat supaya hemat baterai
        handler.postDelayed(loop, nyala ? 33 : 1000);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(loop);
        handler.removeCallbacks(tekanLama);
        hidup = null;
        if (wm != null) akhiriIkut();
        if (suara != null) suara.tutup();
        suara = null;
        if (wm != null) tutupMenu();
        if (kucing != null) wm.removeView(kucing);
        if (mainan != null) wm.removeView(mainan);
        if (balon != null) wm.removeView(balon);
        balon = null;
        kucing = null;
        mainan = null;
        super.onDestroy();
    }
}
