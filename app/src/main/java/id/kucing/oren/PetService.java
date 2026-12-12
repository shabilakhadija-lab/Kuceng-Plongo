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
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

/** Kucing melayang di atas home screen (dan aplikasi lain). */
public class PetService extends Service {
    static final String USIR = "usir", MAKAN = "makan", MAIN = "main";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Cat cat = new Cat();
    private final Runnable loop = this::frame;
    private WindowManager wm;
    private View kucing, mainan;
    private WindowManager.LayoutParams posKucing, posMainan;
    private long last;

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
        if (MAKAN.equals(perintah)) cat.makan();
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
                .setContentText("Ketuk untuk membuka, atau sembunyikan")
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

        kucing = new View(this) {
            @Override
            protected void onDraw(Canvas c) {
                c.translate(-posKucing.x, -posKucing.y);
                cat.draw(c);
            }
        };
        kucing.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) cat.sentuh(e.getRawX(), e.getRawY());
            else if (e.getAction() == MotionEvent.ACTION_MOVE) cat.geserJari(e.getRawX(), e.getRawY());
            else cat.lepas();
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
        posKucing.width = (int) (480 * cat.s);
        posKucing.height = (int) (560 * cat.s);
        posKucing.x = (int) (cat.x - 240 * cat.s);
        posKucing.y = (int) (cat.y - 480 * cat.s);
    }

    private void taruhMainan() {
        boolean tongkat = Cat.mainan == 2;
        posMainan.width = (int) ((tongkat ? 260 : 200) * cat.s);
        posMainan.height = (int) ((tongkat ? 320 : 130) * cat.s);
        posMainan.x = (int) (cat.ballX - 100 * cat.s);
        posMainan.y = (int) (cat.ballY - posMainan.height + 20 * cat.s);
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

    private void frame() {
        handler.removeCallbacks(loop);
        long now = SystemClock.uptimeMillis();
        boolean nyala = ((PowerManager) getSystemService(Context.POWER_SERVICE)).isInteractive();
        if (nyala) {
            cat.update(Math.min(0.1f, (now - last) / 1000f));
            taruhKucing();
            wm.updateViewLayout(kucing, posKucing);
            kucing.invalidate();
            urusMainan();
        }
        last = now;
        // layar mati: istirahat supaya hemat baterai
        handler.postDelayed(loop, nyala ? 33 : 1000);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(loop);
        if (kucing != null) wm.removeView(kucing);
        if (mainan != null) wm.removeView(mainan);
        kucing = null;
        mainan = null;
        super.onDestroy();
    }
}
