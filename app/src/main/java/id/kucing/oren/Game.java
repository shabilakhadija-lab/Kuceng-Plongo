package id.kucing.oren;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Mini game: lari, sepeda, dan mobil (ketuk untuk melompat), serta voli (geser untuk bergerak). */
class Game {
    static final int LARI = 0, SEPEDA = 1, MOBIL = 2, VOLI = 3;
    static final String[] NAMA = {"Lari loncat", "Balap sepeda", "Naik mobil", "Voli kucing"};
    static final int MENANG = 7;

    final int mode;
    final Cat kucing = new Cat();
    private final Cat lawan = new Cat();
    private final int jenisLawan;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random acak;
    float w, h, s, tanah;
    boolean mulai, selesai;
    int skor, skorLawan, terbaik;
    private float waktu, jeda;
    // lari / kendaraan
    float tinggi, vy, laju, sisaJarak;
    final List<float[]> rintangan = new ArrayList<>(); // x, lebar, tinggi, jenis, sudah dilewati
    // voli
    float bx, by, bvx, bvy, tujuan, lawanX, meleset;

    Game(int mode, long benih) {
        this.mode = mode;
        acak = new Random(benih);
        jenisLawan = (Cat.jenis + 1 + acak.nextInt(Cat.JENIS.length - 1)) % Cat.JENIS.length;
        kucing.bebas = true;
        lawan.bebas = true;
    }

    void ukuran(float lebar, float tinggiLayar) {
        w = lebar;
        h = tinggiLayar;
        s = Math.min(w / 1800f, h / 1100f);
        tanah = h * 0.8f;
        kucing.resize((int) w, (int) h, s);
        lawan.resize((int) w, (int) h, s);
        ulang();
    }

    void ulang() {
        mulai = false;
        selesai = false;
        skor = skorLawan = 0;
        tinggi = vy = 0;
        rintangan.clear();
        laju = (mode == MOBIL ? 950 : mode == SEPEDA ? 850 : 750) * s;
        sisaJarak = w * 0.4f;
        kucing.x = w * (mode == VOLI ? 0.22f : 0.24f);
        tujuan = kucing.x;
        lawanX = w * 0.78f;
        sajikan(true);
    }

    // ---- sentuhan ----
    void tekan(float px) {
        if (selesai) {
            if (jeda <= 0) ulang();
            return;
        }
        mulai = true;
        if (mode == VOLI) {
            geser(px);
        } else if (tinggi <= 0) {
            vy = (mode == MOBIL ? 1500 : 1420) * s;
            kucing.bunyi = Cat.BOING;
        }
    }

    void geser(float px) {
        tujuan = Math.max(140 * s, Math.min(w / 2 - 270 * s, px));
    }

    void update(float dt) {
        waktu += dt;
        jeda -= dt;
        kucing.animasi(dt);
        lawan.animasi(dt);
        if (!mulai || selesai) return;
        if (mode == VOLI) voli(dt);
        else lari(dt);
    }

    private void akhiri() {
        selesai = true;
        jeda = 0.8f;
        terbaik = Math.max(terbaik, skor);
    }

    private void lari(float dt) {
        vy -= 3600 * s * dt;
        tinggi = Math.max(0, tinggi + vy * dt);
        if (tinggi <= 0) vy = 0;
        laju = Math.min(laju + 14 * s * dt, 1600 * s);
        sisaJarak -= laju * dt;
        if (sisaJarak <= 0) {
            float lebar = (70 + acak.nextInt(50)) * s, t = (80 + acak.nextInt(70)) * s;
            rintangan.add(new float[]{w + lebar, lebar, t, acak.nextInt(3), 0});
            sisaJarak = laju * (1.15f + acak.nextFloat() * 0.9f);
        }
        float badan = (mode == LARI ? 110 : 150) * s;
        for (int i = rintangan.size() - 1; i >= 0; i--) {
            float[] r = rintangan.get(i);
            r[0] -= laju * dt;
            if (Math.abs(r[0] - kucing.x) < badan + r[1] / 2 && tinggi < r[2] * 0.9f) {
                kucing.bunyi = Cat.PROTES;
                akhiri();
            } else if (r[4] == 0 && r[0] + r[1] / 2 < kucing.x - badan) {
                r[4] = 1;
                skor++;
                if (skor % 10 == 0) kucing.bunyi = Cat.MEONG;
            }
            if (r[0] < -r[1]) rintangan.remove(i);
        }
    }

    private void sajikan(boolean olehKita) {
        bx = (olehKita ? w * 0.22f : w * 0.78f);
        by = tanah - 700 * s;
        bvx = 0;
        bvy = 0;
        meleset = 0;
    }

    /** Pukul bola supaya melambung melewati net dan jatuh di x = sasaran. */
    private void pukul(float sasaran) {
        float g = 1500 * s, naik = 1380 * s, jatuh = Math.max(0, tanah - 130 * s - by);
        float lama = (naik + (float) Math.sqrt(naik * naik + 2 * g * jatuh)) / g;
        bvy = -naik;
        bvx = (sasaran - bx) / lama;
        kucing.bunyi = Cat.BOING;
    }

    private boolean kena(float cx) {
        float cy = tanah - 140 * s;
        return bvy >= 0 && Math.hypot(bx - cx, by - cy) < 180 * s;
    }

    private void voli(float dt) {
        float langkah = 1500 * s * dt;
        kucing.x += Math.max(-langkah, Math.min(langkah, tujuan - kucing.x));
        // lawan mengejar bola yang menuju ke areanya, kadang salah perkiraan
        float incar = w * 0.75f;
        if (bx > w / 2 || bvx > 0) {
            // perkirakan tempat bola akan turun setinggi kepala
            float a = 750 * s, jatuh = tanah - 140 * s - by;
            float sisa = (-bvy + (float) Math.sqrt(Math.max(0, bvy * bvy + 4 * a * jatuh))) / (2 * a);
            incar = Math.min(w - 140 * s, Math.max(w / 2 + 270 * s, bx + bvx * sisa + 65 * s + meleset));
        }
        float gerak = 800 * s * dt;
        lawanX += Math.max(-gerak, Math.min(gerak, incar - lawanX));

        float lamaX = bx;
        bvy += 1500 * s * dt;
        bx += bvx * dt;
        by += bvy * dt;
        float radius = 45 * s;
        if (bx < radius) {
            bx = radius;
            bvx = Math.abs(bvx);
        } else if (bx > w - radius) {
            bx = w - radius;
            bvx = -Math.abs(bvx);
        }
        // net
        if (by > tanah - 430 * s && (lamaX - w / 2) * (bx - w / 2) <= 0) {
            bvx = -bvx * 0.5f;
            bx = lamaX;
        }
        if (bx < w / 2 && kena(kucing.x + 65 * s)) {
            pukul(w * 0.56f + acak.nextFloat() * w * 0.38f);
            // makin lebar salahnya, makin besar peluang lawan gagal
            meleset = (acak.nextFloat() - 0.5f) * 470 * s;
        } else if (bx > w / 2 && kena(lawanX - 65 * s)) {
            pukul(w * 0.07f + acak.nextFloat() * w * 0.36f);
            meleset = 0;
        }
        if (by >= tanah - radius) {
            boolean poinKita = bx > w / 2;
            if (poinKita) skor++;
            else skorLawan++;
            kucing.bunyi = poinKita ? Cat.MEONG : Cat.PROTES;
            if (skor >= MENANG || skorLawan >= MENANG) akhiri();
            sajikan(!poinKita);
            mulai = selesai;   // tunggu ketukan untuk servis berikutnya
        }
    }

    // ---- gambar ----
    void gambar(Canvas c) {
        c.drawColor(mode == VOLI ? 0xFF81D4FA : 0xFFB3E5FC);
        oval(c, w * 0.82f, h * 0.14f, 90 * s, 90 * s, 0xFFFFE082);
        float geserLatar = mode == VOLI ? 0 : waktu * (mulai && !selesai ? laju * 0.2f : 0);
        for (int i = 0; i < 4; i++) {
            float ax = ((i * w * 0.34f - geserLatar) % (w * 1.36f) + w * 1.36f) % (w * 1.36f) - w * 0.18f;
            float ay = h * (0.2f + (i % 2) * 0.09f);
            oval(c, ax, ay, 110 * s, 45 * s, 0xEEFFFFFF);
            oval(c, ax + 70 * s, ay - 25 * s, 70 * s, 45 * s, 0xEEFFFFFF);
        }
        kotak(c, 0, tanah, w, h, mode == VOLI ? 0xFFFFCC80 : mode == LARI ? 0xFF8BC34A : 0xFF78909C);
        if (mode == SEPEDA || mode == MOBIL) {
            float jalan = mulai && !selesai ? (waktu * laju) % (220 * s) : 0;
            for (float gx = -jalan; gx < w; gx += 220 * s) kotak(c, gx, tanah + 55 * s, gx + 110 * s, tanah + 75 * s, 0xFFFFFFFF);
        }
        if (mode == VOLI) gambarVoli(c);
        else gambarLari(c);
        tulisan(c);
    }

    private void gambarLari(Canvas c) {
        for (float[] r : rintangan) {
            float kiri = r[0] - r[1] / 2, kanan = r[0] + r[1] / 2, atas = tanah - r[2];
            if (r[3] == 0) { // kardus
                kotak(c, kiri, atas, kanan, tanah, 0xFFC68B59);
                kotak(c, r[0] - 9 * s, atas, r[0] + 9 * s, tanah, 0xFFA1693A);
            } else if (r[3] == 1) { // batu
                oval(c, r[0], tanah - r[2] * 0.45f, r[1] / 2, r[2] * 0.55f, 0xFF607D8B);
            } else { // pot bunga
                kotak(c, kiri + 10 * s, tanah - r[2] * 0.55f, kanan - 10 * s, tanah, 0xFFD84315);
                oval(c, r[0], tanah - r[2] * 0.75f, r[1] * 0.45f, r[2] * 0.25f, 0xFF43A047);
                oval(c, r[0], atas + 8 * s, 18 * s, 18 * s, 0xFFEC407A);
            }
        }
        float x = kucing.x, y = tanah - tinggi;
        boolean jalan = mulai && !selesai;
        if (mode == SEPEDA) {
            roda(c, x - 170 * s, y - 72 * s, 72 * s);
            roda(c, x + 200 * s, y - 72 * s, 72 * s);
        }
        kucing.x = x;
        kucing.y = mode == LARI ? y : y - (mode == SEPEDA ? 75 : 95) * s;
        kucing.dir = 1;
        kucing.tanpaBayangan = mode != LARI;
        kucing.state = mode != MOBIL && jalan && tinggi <= 0 ? Cat.JALAN : Cat.DUDUK;
        kucing.draw(c);
        if (mode == SEPEDA) {
            garis(c, x - 170 * s, y - 72 * s, x - 10 * s, y - 60 * s, 16 * s, 0xFFE53935);
            garis(c, x - 10 * s, y - 60 * s, x + 150 * s, y - 130 * s, 16 * s, 0xFFE53935);
            garis(c, x - 170 * s, y - 72 * s, x - 70 * s, y - 140 * s, 16 * s, 0xFFE53935);
            garis(c, x - 70 * s, y - 140 * s, x - 10 * s, y - 60 * s, 16 * s, 0xFFE53935);
            garis(c, x + 200 * s, y - 72 * s, x + 135 * s, y - 185 * s, 16 * s, 0xFFE53935);
            garis(c, x + 100 * s, y - 190 * s, x + 160 * s, y - 180 * s, 18 * s, 0xFF263238);
            double a = jalan ? waktu * 12 : 0;
            float kx = x - 10 * s + (float) Math.cos(a) * 36 * s, ky = y - 60 * s + (float) Math.sin(a) * 36 * s;
            garis(c, x - 10 * s, y - 60 * s, kx, ky, 10 * s, 0xFF455A64);
            garis(c, kx - 20 * s, ky, kx + 20 * s, ky, 14 * s, 0xFF263238);
        } else if (mode == MOBIL) {
            kotak(c, x - 250 * s, y - 135 * s, x + 270 * s, y - 40 * s, 0xFFE53935);
            oval(c, x + 265 * s, y - 88 * s, 45 * s, 47 * s, 0xFFE53935);
            garis(c, x + 190 * s, y - 135 * s, x + 150 * s, y - 225 * s, 14 * s, 0xFF455A64);
            kotak(c, x - 250 * s, y - 100 * s, x + 270 * s, y - 80 * s, 0xFFFFFFFF);
            oval(c, x + 285 * s, y - 108 * s, 18 * s, 22 * s, 0xFFFFF59D);
            roda(c, x - 150 * s, y - 45 * s, 58 * s);
            roda(c, x + 175 * s, y - 45 * s, 58 * s);
        }
        kucing.y = tanah;
    }

    private void roda(Canvas c, float cx, float cy, float r) {
        oval(c, cx, cy, r, r, 0xFF263238);
        oval(c, cx, cy, r * 0.68f, r * 0.68f, 0xFFCFD8DC);
        double a = mulai && !selesai ? waktu * 11 : 0;
        for (int i = 0; i < 3; i++) {
            float dx = (float) Math.cos(a + i * Math.PI / 3) * r * 0.66f, dy = (float) Math.sin(a + i * Math.PI / 3) * r * 0.66f;
            garis(c, cx - dx, cy - dy, cx + dx, cy + dy, r * 0.1f, 0xFF546E7A);
        }
        oval(c, cx, cy, r * 0.18f, r * 0.18f, 0xFF263238);
    }

    private void gambarVoli(Canvas c) {
        kotak(c, w / 2 - 9 * s, tanah - 440 * s, w / 2 + 9 * s, tanah, 0xFF5D4037);
        for (int i = 0; i < 8; i++) kotak(c, w / 2 - 7 * s, tanah - (430 - i * 30) * s, w / 2 + 7 * s, tanah - (418 - i * 30) * s, 0xFFFFFFFF);
        float x = kucing.x;
        kucing.y = tanah;
        kucing.dir = 1;
        kucing.state = Math.abs(tujuan - x) > 8 * s ? Cat.JALAN : Cat.DUDUK;
        kucing.draw(c);
        final int jenis = Cat.jenis, baju = Cat.baju;
        Cat.jenis = jenisLawan;
        Cat.baju = 0;
        lawan.x = lawanX;
        lawan.y = tanah;
        lawan.dir = -1;
        lawan.state = Cat.DUDUK;
        lawan.draw(c);
        Cat.jenis = jenis;
        Cat.baju = baju;
        oval(c, bx, by, 55 * s, 55 * s, 0xFFFFFFFF);
        double a = bx / (55 * s);
        for (int i = 0; i < 3; i++) {
            oval(c, bx + (float) Math.cos(a + i * 2.1) * 28 * s, by + (float) Math.sin(a + i * 2.1) * 28 * s, 18 * s, 18 * s,
                    i == 0 ? 0xFFFFD54F : i == 1 ? 0xFF42A5F5 : 0xFFEF5350);
        }
    }

    private void tulisan(Canvas c) {
        p.setStyle(Paint.Style.FILL);
        String atas = mode == VOLI ? "Kamu " + skor + " - " + skorLawan + " " + Cat.JENIS[jenisLawan]
                : "Skor " + skor + "   Terbaik " + Math.max(terbaik, skor);
        tengah(c, atas, h * 0.09f, 70 * s);
        if (selesai) {
            tengah(c, mode == VOLI ? (skor > skorLawan ? "Kamu menang!" : "Kamu kalah!") : "Aduh, nabrak!", h * 0.42f, 110 * s);
            tengah(c, "Ketuk untuk main lagi", h * 0.42f + 90 * s, 60 * s);
        } else if (!mulai) {
            tengah(c, mode == VOLI ? "Sentuh lalu geser untuk bergerak" : "Ketuk untuk melompat", h * 0.42f, 70 * s);
        }
    }

    private void tengah(Canvas c, String teks, float y, float huruf) {
        p.setTextSize(huruf);
        float x = (w - p.measureText(teks)) / 2;
        p.setColor(0xFF1A237E);
        c.drawText(teks, x, y, p);
    }

    private void oval(Canvas c, float cx, float cy, float rx, float ry, int warna) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(warna);
        android.graphics.RectF r = new android.graphics.RectF(cx - rx, cy - ry, cx + rx, cy + ry);
        c.drawOval(r, p);
    }

    private void kotak(Canvas c, float kiri, float atas, float kanan, float bawah, int warna) {
        p.setStyle(Paint.Style.FILL);
        p.setColor(warna);
        c.drawRect(kiri, atas, kanan, bawah, p);
    }

    private void garis(Canvas c, float x1, float y1, float x2, float y2, float tebal, int warna) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(tebal);
        p.setColor(warna);
        c.drawLine(x1, y1, x2, y2, p);
    }
}
