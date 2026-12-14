package id.kucing.oren;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/** Layar mini game. Kucing di home screen disembunyikan selama bermain. */
public class GameActivity extends Activity {
    private Suara suara;
    private Game game;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Simpan.muat(this);
        suara = new Suara(this);
        pilih();
    }

    private void pilih() {
        new AlertDialog.Builder(this).setTitle("Main apa?")
                .setItems(Game.NAMA, (d, n) -> mulai(n))
                .setOnCancelListener(d -> {
                    if (game == null) finish();
                }).show();
    }

    private void mulai(int mode) {
        final SharedPreferences pref = getSharedPreferences("kucing", Context.MODE_PRIVATE);
        game = new Game(mode, System.nanoTime());
        game.terbaik = pref.getInt("terbaik" + (mode == Game.SEPEDA || mode == Game.MOBIL ? mode + 10 : mode), 0);
        View layar = new View(this) {
            private long last = SystemClock.uptimeMillis();

            @Override
            protected void onSizeChanged(int w, int h, int oldW, int oldH) {
                game.ukuran(w, h);
            }

            @Override
            protected void onDraw(Canvas c) {
                long now = SystemClock.uptimeMillis();
                game.update(Math.min(0.033f, (now - last) / 1000f));
                last = now;
                game.gambar(c);
                suara.urus(game.kucing);
                if (game.selesai && game.terbaik > pref.getInt("terbaik" + (mode == Game.SEPEDA || mode == Game.MOBIL ? mode + 10 : mode), 0)) {
                    pref.edit().putInt("terbaik" + (mode == Game.SEPEDA || mode == Game.MOBIL ? mode + 10 : mode), game.terbaik).apply();
                }
                postInvalidateDelayed(16);
            }
        };
        layar.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) game.tekan(e.getX());
            else if (e.getAction() == MotionEvent.ACTION_MOVE) game.geser(e.getX());
            else game.lepas();
            return true;
        });
        setContentView(layar);
    }

    @Override
    protected void onStart() {
        super.onStart();
        PetService.tampak(false);
    }

    @Override
    protected void onStop() {
        PetService.tampak(true);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        suara.tutup();
        super.onDestroy();
    }
}
