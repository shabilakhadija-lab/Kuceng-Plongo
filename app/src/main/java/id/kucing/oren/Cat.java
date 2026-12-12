package id.kucing.oren;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Random;

/** Otak dan gambar si kucing. Dipakai oleh wallpaper dan layar aplikasi. */
class Cat {
    static final int DUDUK = 0, JALAN = 1, TIDUR = 2, KEJAR = 3, SENANG = 4, MAKAN = 5, ANGKAT = 6, JATUH = 7;

    static Bitmap foto;
    static final String[] BAJU = {"Tanpa baju", "Dokter", "Polisi", "Koki", "Pemadam", "Pilot",
            "Astronot", "Guru", "Raja", "Penyihir", "Bajak Laut", "Santa", "Superhero", "Ulang Tahun"};
    static final String[] MAINAN = {"Bola benang", "Tikus mainan", "Tongkat bulu", "Ikan", "Laser merah"};
    static final String[] BULU = {"Asli", "Oren", "Hitam", "Abu-abu", "Putih", "Cokelat", "Pink", "Biru"};
    static int baju, mainan, bulu;

    int state = DUDUK;
    float x, y, targetX, targetY;
    float ballX, ballY, ballVx;
    boolean ball;
    /** true = kucing melayang di home screen, boleh ke mana saja. */
    boolean bebas;
    float w, h, s = 1;
    private float t, timer = 2, dir = 1, jatuhKe, vy, arahY;
    private float awalX, awalY, lalu, geser, pegangX, pegangY;
    private int sentuhan; // 0 tidak, 1 baru disentuh, 2 dielus, 3 diangkat
    private final Random acak = new Random();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint pFoto = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private int buluTerpasang = -1;
    private final Path path = new Path();
    private final RectF r = new RectF();

    void resize(int width, int height) {
        resize(width, height, Math.min(width, height) / 900f);
    }

    void resize(int width, int height, float skala) {
        w = width;
        h = height;
        s = skala;
        x = w / 2;
        y = h * 0.8f;
    }

    boolean isOnCat(float px, float py) {
        return Math.abs(px - x) < 220 * s && py > y - 340 * s && py < y + 40 * s;
    }

    void pet() {
        state = SENANG;
        timer = 2.5f;
        ball = false;
    }

    void makan() {
        state = MAKAN;
        timer = 4;
        ball = false;
    }

    void throwBall(float px, float py) {
        ball = true;
        ballX = px;
        ballY = clampY(py);
        ballVx = (px > x ? 1 : -1) * 260 * s;
        state = KEJAR;
        timer = 8;
    }

    void dragToy(float px, float py) {
        ball = true;
        ballX = px;
        ballY = clampY(py);
        ballVx = 0;
        state = KEJAR;
        timer = 8;
    }

    // ---- sentuhan: ketuk = pet, geser samping = elus, tarik ke atas = angkat ----
    void sentuh(float px, float py) {
        sentuhan = 1;
        awalX = lalu = px;
        awalY = py;
        geser = 0;
        pegangX = x - px;
        pegangY = y - py;
    }

    void geserJari(float px, float py) {
        if (sentuhan == 0) return;
        float dx = px - awalX, dy = py - awalY;
        if (sentuhan == 1 && Math.hypot(dx, dy) > 30 * s) {
            sentuhan = -dy > Math.abs(dx) ? 3 : 2;
        }
        if (sentuhan == 3) {
            state = ANGKAT;
            ball = false;
            timer = 1;
            x = clampX(px + pegangX);
            y = clampY(py + pegangY);
        } else if (sentuhan == 2) {
            geser += Math.abs(px - lalu);
            if (geser > 40 * s) {
                pet();
                geser = 0;
            }
        }
        lalu = px;
    }

    void lepas() {
        if (sentuhan == 1) pet();
        if (sentuhan == 3) {
            state = JATUH;
            vy = 0;
            jatuhKe = clampY(y + 120 * s);
            timer = 5;
        }
        sentuhan = 0;
    }

    float clampY(float v) {
        if (bebas) return Math.max(470 * s, Math.min(h - 40 * s, v));
        return Math.max(h * 0.55f, Math.min(h * 0.9f, v));
    }

    float clampX(float v) {
        return Math.max(230 * s, Math.min(w - 230 * s, v));
    }

    void update(float dt) {
        t += dt;
        if (state == ANGKAT) return;
        if (state == JATUH) {
            vy += 2600 * s * dt;
            y += vy * dt;
            if (y >= jatuhKe) {
                y = jatuhKe;
                state = DUDUK;
                timer = 6;
            }
            return;
        }
        timer -= dt;
        arahY = 0;
        if (ball) {
            ballX += ballVx * dt;
            ballVx *= Math.pow(0.4, dt);
            if (ballX < 40 * s || ballX > w - 40 * s) ballVx = -ballVx;
            ballX = Math.max(40 * s, Math.min(w - 40 * s, ballX));
        }
        if (state == KEJAR) {
            if (move(ballX, ballY, 420 * s * dt)) {
                float arah = ballX < w / 2 ? 1 : -1;
                if (mainan == 3) {
                    makan();
                } else if (mainan == 4) {
                    ballX = clampX(acak.nextFloat() * w);
                    ballY = clampY(acak.nextFloat() * h);
                } else {
                    ballVx = arah * (250 + acak.nextInt(250)) * s;
                }
            }
        } else if (state == JALAN) {
            if (move(targetX, targetY, 170 * s * dt)) timer = 0;
        }
        if (timer <= 0) nextMood();
    }

    private boolean move(float tx, float ty, float step) {
        float dx = clampX(tx) - x, dy = ty - y;
        float d = (float) Math.hypot(dx, dy);
        if (Math.abs(dx) > 2) dir = dx > 0 ? 1 : -1;
        if (d <= Math.max(step, 30 * s)) return true;
        arahY = dy / d;
        x += dx / d * step;
        y += dy / d * step;
        return false;
    }

    private void nextMood() {
        ball = false;
        int n = acak.nextInt(10);
        if (n < 6) {
            state = JALAN;
            targetX = clampX(acak.nextFloat() * w);
            targetY = clampY(acak.nextFloat() * h);
            timer = 14;
        } else if (n < 7) {
            state = TIDUR;
            timer = 7;
        } else {
            state = DUDUK;
            timer = 4;
        }
    }

    private void oval(Canvas c, float cx, float cy, float rx, float ry, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        r.set(cx - rx, cy - ry, cx + rx, cy + ry);
        c.drawOval(r, p);
    }

    private void line(Canvas c, float x1, float y1, float x2, float y2, float width, int color) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(width);
        p.setColor(color);
        c.drawLine(x1, y1, x2, y2, p);
    }

    private void triangle(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3, int color) {
        path.reset();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    private void aturWarna() {
        if (buluTerpasang == bulu) return;
        buluTerpasang = bulu;
        // pengali merah, hijau, biru, lalu tambahan terang
        final float[][] k = {null, {1.15f, 0.72f, 0.36f, 0}, {0.28f, 0.27f, 0.3f, 12}, {0.72f, 0.76f, 0.82f, 0},
                {1.12f, 1.12f, 1.12f, 18}, {0.72f, 0.5f, 0.34f, 0}, {1.15f, 0.82f, 0.93f, 10}, {0.76f, 0.9f, 1.12f, 8}};
        if (bulu == 0) {
            pFoto.setColorFilter(null);
            return;
        }
        float[] m = new float[20];
        for (int i = 0; i < 3; i++) {
            m[i * 5] = 0.3f * k[bulu][i];
            m[i * 5 + 1] = 0.59f * k[bulu][i];
            m[i * 5 + 2] = 0.11f * k[bulu][i];
            m[i * 5 + 4] = k[bulu][3];
        }
        m[18] = 1;
        pFoto.setColorFilter(new ColorMatrixColorFilter(m));
    }

    /** Telinga berujung membulat: pangkal luar, puncak, pangkal dalam. */
    private void telinga(Canvas c, float x1, float y1, float px, float py, float x2, float y2) {
        final int[] luar = {0xFFDFA76C, 0xFFE8913A, 0xFF302D34, 0xFF80868E, 0xFFEDEDED, 0xFF825535, 0xFFEFA5BD, 0xFF7FA5DA};
        lengkung(c, x1, y1, px, py, x2, y2, luar[bulu]);
        float mx = (x1 + x2) / 2, my = (y1 + y2) / 2;
        lengkung(c, mx + (x1 - mx) * 0.6f, my + (y1 - my) * 0.6f, mx + (px - mx) * 0.76f, my + (py - my) * 0.76f,
                mx + (x2 - mx) * 0.6f, my + (y2 - my) * 0.6f, 0xFFEFAFA0);
        for (int i = -1; i <= 1; i++) {
            line(c, mx + i * 12, my, mx + i * 7 + (px - mx) * 0.3f, my + (py - my) * 0.3f, 4, 0xCCFFF3E0);
        }
    }

    private void lengkung(Canvas c, float x1, float y1, float px, float py, float x2, float y2, int color) {
        path.reset();
        path.moveTo(x1, y1);
        path.quadTo(x1 + (px - x1) * 0.35f, y1 + (py - y1) * 0.8f, x1 + (px - x1) * 0.85f, y1 + (py - y1) * 0.96f);
        path.quadTo(px, py - 4, px + (x2 - px) * 0.18f, py + (y2 - py) * 0.08f);
        path.quadTo(px + (x2 - px) * 0.7f, py + (y2 - py) * 0.45f, x2, y2);
        path.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        c.drawPath(path, p);
    }

    private void kotak(Canvas c, float l, float atas, float kanan, float bawah, int color) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        r.set(l, atas, kanan, bawah);
        c.drawRect(r, p);
    }

    private void dasi(Canvas c, int color) {
        triangle(c, -8, 6, 28, 6, 10, 26, color);
        triangle(c, 10, 18, -8, 62, 28, 62, color);
    }

    private void kacamata(Canvas c) {
        for (float ex : new float[]{-39, 64}) {
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(7);
            p.setColor(0xFF222222);
            r.set(ex - 34, -149, ex + 34, -85);
            c.drawOval(r, p);
        }
        line(c, -5, -120, 30, -120, 7, 0xFF222222);
    }

    private void aksesori(Canvas c) {
        final int emas = 0xFFFFD23F, putih = 0xFFFFFFFF, hitam = 0xFF222222, merah = 0xFFD62839;
        switch (baju) {
            case 1: // dokter
                kotak(c, -45, -215, 75, -168, putih);
                kotak(c, 7, -210, 23, -174, merah);
                kotak(c, -3, -200, 33, -184, merah);
                line(c, -50, 0, -25, 55, 9, 0xFF555F6B);
                line(c, -25, 55, 25, 55, 9, 0xFF555F6B);
                oval(c, 40, 55, 18, 18, 0xFFB0BEC5);
                break;
            case 2: // polisi
                oval(c, 14, -195, 85, 38, 0xFF1F3A93);
                kotak(c, -68, -192, 96, -168, 0xFF152A6B);
                oval(c, 14, -166, 70, 11, hitam);
                oval(c, 14, -195, 17, 17, emas);
                dasi(c, 0xFF101A40);
                break;
            case 3: // koki
                oval(c, -30, -232, 45, 42, putih);
                oval(c, 60, -232, 45, 42, putih);
                oval(c, 15, -252, 52, 48, putih);
                kotak(c, -45, -222, 75, -168, putih);
                line(c, -40, -180, 70, -180, 5, 0xFFCCCCCC);
                triangle(c, -35, 0, 55, 0, 10, 45, merah);
                break;
            case 4: // pemadam
                oval(c, 14, -188, 80, 55, merah);
                kotak(c, -85, -185, 113, -166, 0xFFA61E2C);
                triangle(c, -6, -225, 34, -225, 14, -185, emas);
                break;
            case 5: // pilot
                oval(c, 14, -196, 82, 34, putih);
                kotak(c, -62, -192, 90, -170, 0xFF22304A);
                oval(c, 14, -168, 66, 11, hitam);
                line(c, -25, -183, 53, -183, 8, emas);
                dasi(c, hitam);
                break;
            case 6: // astronot
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(16);
                p.setColor(0xFFE8ECF0);
                r.set(-165, -255, 185, 45);
                c.drawOval(r, p);
                oval(c, 14, -105, 170, 148, 0x2290CAF9);
                line(c, -115, -190, -75, -225, 12, 0xAAFFFFFF);
                kotak(c, -30, 25, 50, 55, 0xFF90A4AE);
                oval(c, -12, 40, 7, 7, merah);
                oval(c, 12, 40, 7, 7, 0xFF43A047);
                break;
            case 7: // guru
                kacamata(c);
                dasi(c, 0xFF6D4C41);
                break;
            case 8: // raja
                kotak(c, -45, -200, 75, -165, emas);
                for (int i = 0; i < 3; i++) {
                    triangle(c, -45 + i * 40, -198, -5 + i * 40, -198, -25 + i * 40, -250, emas);
                    oval(c, -25 + i * 40, -250, 10, 10, merah);
                }
                oval(c, 14, -182, 12, 12, 0xFF1E63D6);
                break;
            case 9: // penyihir
                triangle(c, -60, -175, 90, -175, 40, -315, 0xFF3B2A78);
                oval(c, 14, -172, 120, 18, 0xFF2D2060);
                oval(c, 20, -220, 10, 10, emas);
                oval(c, 38, -262, 7, 7, emas);
                break;
            case 10: // bajak laut
                oval(c, 14, -188, 100, 40, hitam);
                kotak(c, -86, -188, 114, -168, hitam);
                oval(c, 14, -198, 16, 14, putih);
                line(c, -110, -160, 110, -100, 6, hitam);
                oval(c, 64, -117, 30, 28, hitam);
                break;
            case 11: // santa
                triangle(c, -55, -175, 85, -175, 105, -285, merah);
                line(c, -55, -172, 85, -172, 30, putih);
                oval(c, 105, -285, 24, 24, putih);
                break;
            case 12: // superhero: topeng mata
                for (float ex : new float[]{-39, 64}) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(20);
                    p.setColor(0xFF1E63D6);
                    r.set(ex - 36, -150, ex + 36, -86);
                    c.drawOval(r, p);
                }
                oval(c, 10, 35, 24, 24, emas);
                break;
            case 13: // ulang tahun
                triangle(c, -30, -175, 60, -175, 15, -285, 0xFFFF5C8A);
                line(c, -8, -205, 38, -205, 10, emas);
                line(c, 3, -240, 27, -240, 10, 0xFF4FC3F7);
                oval(c, 15, -285, 16, 16, emas);
                break;
        }
    }

    void gambarMainan(Canvas c) {
        float bx = ballX, by = ballY;
        if (mainan == 1) { // tikus
            line(c, bx - 40 * s, by - 20 * s, bx - 95 * s, by - 45 * s, 6 * s, 0xFFEFAFA0);
            oval(c, bx, by - 24 * s, 50 * s, 26 * s, 0xFF9AA3AD);
            oval(c, bx + 25 * s, by - 48 * s, 15 * s, 15 * s, 0xFFEFAFA0);
            oval(c, bx + 34 * s, by - 28 * s, 5 * s, 5 * s, 0xFF222222);
        } else if (mainan == 2) { // tongkat bulu
            float goyang = (float) Math.sin(t * 7) * 18 * s;
            line(c, bx + 130 * s, by - 280 * s, bx + goyang, by - 90 * s, 7 * s, 0xFFC8A165);
            int[] bulu = {0xFF4FC3F7, 0xFFFF5C8A, 0xFFFFD23F};
            for (int i = 0; i < 3; i++) oval(c, bx + goyang + (i - 1) * 24 * s, by - 60 * s, 14 * s, 36 * s, bulu[i]);
        } else if (mainan == 3) { // ikan
            oval(c, bx, by - 28 * s, 48 * s, 27 * s, 0xFF64B5F6);
            triangle(c, bx - 35 * s, by - 28 * s, bx - 80 * s, by - 55 * s, bx - 80 * s, by - 3 * s, 0xFF64B5F6);
            oval(c, bx + 24 * s, by - 34 * s, 6 * s, 6 * s, 0xFF222222);
        } else if (mainan == 4) { // laser
            oval(c, bx, by - 14 * s, 30 * s, 30 * s, 0x44FF1744);
            oval(c, bx, by - 14 * s, 13 * s, 13 * s, 0xFFFF1744);
        } else {
            oval(c, bx, by - 35 * s, 35 * s, 35 * s, 0xFFE8476A);
            line(c, bx - 25 * s, by - 50 * s, bx + 25 * s, by - 20 * s, 5 * s, 0xFFFFB3C1);
            line(c, bx - 30 * s, by - 30 * s, bx + 10 * s, by - 8 * s, 5 * s, 0xFFFFB3C1);
        }
    }

    private void kaki(Canvas c, float kx, float ayun, int warna) {
        float ujung = kx + ayun * 32, angkat = Math.max(0, ayun) * 14;
        line(c, kx, -90, ujung, -20 - angkat, 40, warna);
        oval(c, ujung + 8, -14 - angkat, 28, 16, warna);
    }

    void draw(Canvas c) {
        final int pink = 0xFFFF7B93;
        if (ball && !bebas) gambarMainan(c);
        boolean jalan = state == JALAN || state == KEJAR;
        boolean angkat = state == ANGKAT || state == JATUH;
        boolean panjat = jalan && Math.abs(arahY) > 0.7f;
        boolean tidur = state == TIDUR;
        final int[][] warna = { // badan, bayangan, corak, ujung ekor
                {0xFFF6EAD6, 0xFFE4D3B8, 0xFFE0A465, 0xFFC9854A}, {0xFFF2A14A, 0xFFD9873A, 0xFFD9700A, 0xFFB85C05},
                {0xFF36333A, 0xFF242228, 0xFF4A4650, 0xFF5A5660}, {0xFF9AA0A8, 0xFF80868E, 0xFF6D737C, 0xFF565C65},
                {0xFFFBFBFB, 0xFFE2E2E2, 0xFFF0F0F0, 0xFFD5D5D5}, {0xFF9B6B45, 0xFF825535, 0xFF6E4527, 0xFF55341C},
                {0xFFFFC1D5, 0xFFEFA5BD, 0xFFFF8FB1, 0xFFE86F95}, {0xFFAFCBF0, 0xFF93B2DD, 0xFF6F99D6, 0xFF4C78BA}};
        final int putih = warna[bulu][0], bayang = warna[bulu][1], oren = warna[bulu][2], ujungEkor = warna[bulu][3];
        float irama = t * (state == KEJAR ? 16 : 9);
        float ayun = jalan ? (float) Math.sin(irama) : angkat ? (float) Math.sin(t * 5) * 0.3f : 0;
        float lompat = jalan ? Math.abs(ayun) * 12
                : state == SENANG ? Math.abs((float) Math.sin(t * 8)) * 22 : 0;
        float napas = (float) Math.sin(t * 2) * 3;

        c.save();
        c.translate(x, y);
        c.scale(s, s);
        if (!angkat && !panjat) oval(c, 0, 4, 180 - lompat, 22, 0x33000000);
        c.save();
        c.scale(dir, 1);
        c.translate(0, -lompat);
        if (panjat) { // memanjat: badan menghadap atas atau bawah
            c.translate(0, -180);
            c.rotate(arahY < 0 ? -55 : 55);
            c.translate(0, 180);
        }

        // ekor
        float kibas = (float) Math.sin(t * (tidur ? 1 : 4)) * 25;
        float turun = tidur ? 45 : 0;
        line(c, -145, -115 + turun, -195, -160 + turun, 40, oren);
        line(c, -195, -160 + turun, -185 + kibas, -240 + turun, 38, oren);
        oval(c, -185 + kibas, -240 + turun, 19, 19, ujungEkor);

        // kaki belakang (lebih gelap) lalu kaki depan
        if (!tidur) {
            kaki(c, -100, -ayun, bayang);
            kaki(c, 35, ayun, bayang);
        }
        if (baju == 12) { // jubah superhero
            float kepak = (float) Math.sin(t * 6) * 15;
            triangle(c, 20, -170 + turun, -235, -135 + turun + kepak, -150, -30 + turun / 2, 0xFFD62839);
        }
        final int[] warnaBaju = {0, 0xFFFFFFFF, 0xFF1F3A93, 0xFFF4F4F4, 0xFFC0392B, 0xFF22304A,
                0xFFE8ECF0, 0xFF5B8C5A, 0xFF8E2C8E, 0xFF3B2A78, 0xFF3A3A3A, 0xFFC62828, 0xFF1E63D6, 0xFFFF8FB1};
        final int kain = baju == 0 ? putih : warnaBaju[baju];
        oval(c, -40, -110 + turun, 130, 72 + napas, kain);
        if (baju == 0) {
            oval(c, -85, -140 + turun, 55, 32, oren);
            oval(c, 5, -158 + turun, 32, 18, oren);
        } else {
            line(c, -150, -85 + turun, 40, -60 + turun, 9, 0x33000000);
            if (baju == 4) line(c, -155, -105 + turun, 60, -90 + turun, 16, 0xFFFFD93D);
            if (baju == 10) for (int i = 0; i < 4; i++) line(c, -130 + i * 40, -160 + turun, -130 + i * 40, -55 + turun, 14, 0xFFF4F4F4);
        }
        if (!tidur) {
            kaki(c, -135, ayun, putih);
            kaki(c, 0, -ayun, putih);
            if (baju != 0) { // lengan baju
                line(c, -135, -90, -135 + ayun * 18, -52, 44, kain);
                line(c, 0, -90, -ayun * 18, -52, 44, kain);
            }
        } else {
            oval(c, 30, -18, 34, 18, putih);
            oval(c, 95, -18, 34, 18, putih);
        }
        oval(c, 40, -105 + turun, 68, 66, kain);

        // kepala dari foto
        c.save();
        c.translate(65, (tidur ? -55 : state == MAKAN ? -95 + Math.abs((float) Math.sin(t * 9)) * 22 : -125) + napas);
        c.rotate(tidur ? 14 : state == SENANG ? (float) Math.sin(t * 4) * 8 : ayun * 4);
        telinga(c, -106, -114, -114, -204, -34, -168);
        telinga(c, 128, -114, 138, -204, 60, -170);
        if (foto != null) {
            r.set(-150, -185, 150, 34);
            aturWarna();
            c.drawBitmap(foto, null, r, pFoto);
        }
        aksesori(c);
        c.restore();
        if (state == MAKAN) { // mangkuk berisi ikan
            oval(c, 110, -52, 50, 20, 0xFF64B5F6);
            triangle(c, 82, -52, 56, -72, 56, -34, 0xFF64B5F6);
            oval(c, 112, -22, 68, 26, 0xFFD62839);
        }
        c.restore();

        p.setStyle(Paint.Style.FILL);
        p.setTextSize(52);
        if (tidur) {
            p.setColor(0xFFFFFFFF);
            c.drawText("Zzz", 130, -250 - (t * 20 % 40), p);
        }
        if (state == MAKAN || state == ANGKAT) {
            p.setColor(0xFFFFFFFF);
            c.drawText(state == MAKAN ? "Nyam nyam!" : "Meong!", -130, -390, p);
        }
        if (state == SENANG) {
            for (int i = 0; i < 3; i++) {
                float naik = (t * 70 + i * 40) % 120;
                float hx = -110 + i * 110, hy = -330 - naik;
                oval(c, hx - 11, hy, 13, 13, pink);
                oval(c, hx + 11, hy, 13, 13, pink);
                triangle(c, hx - 23, hy + 5, hx + 23, hy + 5, hx, hy + 32, pink);
            }
        }
        c.restore();
    }
}
