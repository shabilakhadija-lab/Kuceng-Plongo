package id.kucing.oren;

import android.content.Context;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

public class CatView extends View {
    final Cat cat = new Cat();
    private long last = SystemClock.uptimeMillis();
    private boolean pegangKucing;
    private Suara suara;

    public CatView(Context context) {
        super(context);
        Simpan.muat(context);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        cat.resize(w, h, Math.min(w / 900f, h / 650f));
    }

    @Override
    protected void onDraw(Canvas c) {
        long now = SystemClock.uptimeMillis();
        cat.update(Math.min(0.1f, (now - last) / 1000f));
        last = now;
        c.drawColor(0xFF2E3A59);
        cat.draw(c);
        if (cat.lelucon != null) {
            float huruf = 15 * getResources().getDisplayMetrics().scaledDensity;
            cat.balon(c, cat.lelucon, getWidth() * 0.05f, getHeight() * 0.03f, getWidth() * 0.9f, huruf);
        }
        Simpan.berat(getContext());
        // kalau kucing di home screen sudah ada, biar dia saja yang bersuara
        if (suara != null && PetService.hidup == null) suara.urus(cat);
        else cat.bunyi = 0;
        postInvalidateDelayed(33);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        suara = new Suara(getContext());
    }

    @Override
    protected void onDetachedFromWindow() {
        if (suara != null) suara.tutup();
        suara = null;
        super.onDetachedFromWindow();
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        float px = e.getX(), py = e.getY();
        if (e.getAction() == MotionEvent.ACTION_DOWN) {
            getParent().requestDisallowInterceptTouchEvent(true);
            pegangKucing = cat.isOnCat(px, py);
            if (pegangKucing) cat.sentuh(px, py);
            else if (!cat.ball) cat.ikutJari(px, py, true);
        } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
            if (pegangKucing) cat.geserJari(px, py);
            else if (cat.ball) cat.dragToy(px, py);
            else cat.ikutJari(px, py, false);
        } else if (pegangKucing) {
            cat.lepas();
        } else {
            cat.jariLepas();
        }
        return true;
    }
}
