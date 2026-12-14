package id.kucing.oren;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Mini game: lari loncat, sepeda menghindar, mobil menembak tikus, dan voli. */
class Game {
    static final int LARI = 0, SEPEDA = 1, MOBIL = 2, VOLI = 3;
    static final String[] NAMA = {"Lari loncat", "Sepeda hindar rintangan", "Mobil tembak tikus", "Voli kucing"};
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
    // sepeda dan mobil: jalan dilihat dari belakang kendaraan
    float kiriJalan, lebarJalan, posY, tempuh;
    int nyawa;
    boolean ditekan;
    private float jedaMusuh, jedaTembak;
    final List<float[]> tikus = new ArrayList<>();   // x, y, laju, fase
    final List<float[]> peluru = new ArrayList<>();  // x, y
    final List<float[]> letupan = new ArrayList<>(); // x, y, sisa waktu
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
        s = jalanRaya() ? Math.min(w / 2100f, h / 2500f) : Math.min(w / 1800f, h / 1100f);
        lebarJalan = Math.min(w * 0.94f, 1900 * s);
        kiriJalan = (w - lebarJalan) / 2;
        posY = h * 0.86f;
        tanah = h * 0.8f;
        kucing.resize((int) w, (int) h, s);
        lawan.resize((int) w, (int) h, s);
        ulang();
    }

    private boolean jalanRaya() {
        return mode == SEPEDA || mode == MOBIL;
    }

    void ulang() {
        mulai = false;
        selesai = false;
        skor = skorLawan = 0;
        tinggi = vy = 0;
        rintangan.clear();
        laju = jalanRaya() ? h * 0.36f : 750 * s;
        sisaJarak = jalanRaya() ? h * 0.2f : w * 0.4f;
        kucing.x = w * (mode == VOLI ? 0.22f : jalanRaya() ? 0.5f : 0.24f);
        tempuh = 0;
        nyawa = 3;
        ditekan = false;
        jedaMusuh = 0.6f;
        jedaTembak = 0;
        tikus.clear();
        peluru.clear();
        letupan.clear();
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
        ditekan = true;
        if (mode != LARI) {
            geser(px);
        } else if (tinggi <= 0) {
            vy = 1420 * s;
            kucing.bunyi = Cat.BOING;
        }
    }

    void geser(float px) {
        if (jalanRaya()) tujuan = Math.max(kiriJalan + 230 * s, Math.min(kiriJalan + lebarJalan - 230 * s, px));
        else tujuan = Math.max(140 * s, Math.min(w / 2 - 270 * s, px));
    }

    void lepas() {
        ditekan = false;
    }

    void update(float dt) {
        waktu += dt;
        jeda -= dt;
        kucing.animasi(dt);
        lawan.animasi(dt);
        if (!mulai || selesai) return;
        if (mode == VOLI) voli(dt);
        else if (mode == SEPEDA) sepeda(dt);
        else if (mode == MOBIL) mobil(dt);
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
        float badan = 110 * s;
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

    private void setir(float dt) {
        float langkah = 2100 * s * dt;
        kucing.x += Math.max(-langkah, Math.min(langkah, tujuan - kucing.x));
        tempuh += laju * dt;
        laju = Math.min(laju + h * 0.006f * dt, h * 0.72f);
    }

    /** Sepeda: rintangan datang dari depan di tiga lajur, selalu ada satu lajur yang kosong. */
    private void sepeda(float dt) {
        setir(dt);
        sisaJarak -= laju * dt;
        if (sisaJarak <= 0) {
            int kosong = acak.nextInt(3);
            int lain = (kosong + 1 + acak.nextInt(2)) % 3;
            boolean dua = acak.nextInt(3) == 0;
            for (int lajur = 0; lajur < 3; lajur++) {
                if (lajur == kosong || !dua && lajur != lain) continue;
                rintangan.add(new float[]{kiriJalan + lebarJalan * (lajur + 0.5f) / 3, -150 * s, 0, acak.nextInt(4), 0});
            }
            sisaJarak = h * (0.42f + acak.nextFloat() * 0.25f);
        }
        for (int i = rintangan.size() - 1; i >= 0; i--) {
            float[] r = rintangan.get(i);
            r[1] += laju * dt;
            if (Math.abs(r[0] - kucing.x) < 300 * s && r[1] > posY - 240 * s && r[1] < posY + 60 * s) {
                kucing.bunyi = Cat.PROTES;
                akhiri();
            } else if (r[4] == 0 && r[1] > posY + 100 * s) {
                r[4] = 1;
                skor++;
                if (skor % 10 == 0) kucing.bunyi = Cat.MEONG;
            }
            if (r[1] > h + 200 * s) rintangan.remove(i);
        }
    }

    /** Mobil: tahan jari untuk melempar bola benang, geser untuk membidik tikus. */
    private void mobil(float dt) {
        setir(dt);
        jedaTembak -= dt;
        if (ditekan && jedaTembak <= 0) {
            peluru.add(new float[]{kucing.x, posY - 250 * s});
            jedaTembak = 0.28f;
        }
        jedaMusuh -= dt;
        if (jedaMusuh <= 0) {
            float x = kiriJalan + 130 * s + acak.nextFloat() * (lebarJalan - 260 * s);
            tikus.add(new float[]{x, -120 * s, h * (0.17f + acak.nextFloat() * 0.1f) + skor * h * 0.002f, acak.nextFloat() * 6});
            jedaMusuh = Math.max(0.55f, 1.35f - skor * 0.015f) * (0.8f + acak.nextFloat() * 0.4f);
        }
        for (int i = peluru.size() - 1; i >= 0; i--) {
            float[] b = peluru.get(i);
            b[1] -= h * 1.3f * dt;
            boolean habis = b[1] < -80 * s;
            for (int j = tikus.size() - 1; j >= 0 && !habis; j--) {
                float[] m = tikus.get(j);
                if (Math.abs(m[0] - b[0]) < 150 * s && Math.abs(m[1] - b[1]) < 140 * s) {
                    letupan.add(new float[]{m[0], m[1], 0.35f});
                    tikus.remove(j);
                    habis = true;
                    skor++;
                    kucing.bunyi = skor % 10 == 0 ? Cat.MEONG : Cat.CICIT;
                }
            }
            if (habis) peluru.remove(i);
        }
        for (int i = tikus.size() - 1; i >= 0; i--) {
            float[] m = tikus.get(i);
            m[1] += m[2] * dt;
            m[0] += (float) Math.sin(waktu * 5 + m[3]) * 150 * s * dt;
            m[0] = Math.max(kiriJalan + 80 * s, Math.min(kiriJalan + lebarJalan - 80 * s, m[0]));
            if (m[1] > posY - 120 * s) { // lolos atau menabrak mobil
                tikus.remove(i);
                nyawa--;
                kucing.bunyi = Cat.PROTES;
                if (nyawa <= 0) akhiri();
            }
        }
        for (int i = letupan.size() - 1; i >= 0; i--) {
            letupan.get(i)[2] -= dt;
            if (letupan.get(i)[2] <= 0) letupan.remove(i);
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
        if (jalanRaya()) {
            gambarJalan(c);
            tulisan(c);
            return;
        }
        c.drawColor(mode == VOLI ? 0xFF81D4FA : 0xFFB3E5FC);
        oval(c, w * 0.82f, h * 0.14f, 90 * s, 90 * s, 0xFFFFE082);
        float geserLatar = mode == VOLI ? 0 : waktu * (mulai && !selesai ? laju * 0.2f : 0);
        for (int i = 0; i < 4; i++) {
            float ax = ((i * w * 0.34f - geserLatar) % (w * 1.36f) + w * 1.36f) % (w * 1.36f) - w * 0.18f;
            float ay = h * (0.2f + (i % 2) * 0.09f);
            oval(c, ax, ay, 110 * s, 45 * s, 0xEEFFFFFF);
            oval(c, ax + 70 * s, ay - 25 * s, 70 * s, 45 * s, 0xEEFFFFFF);
        }
        kotak(c, 0, tanah, w, h, mode == VOLI ? 0xFFFFCC80 : 0xFF8BC34A);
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
        boolean jalan = mulai && !selesai;
        kucing.y = tanah - tinggi;
        kucing.dir = 1;
        kucing.tanpaBayangan = false;
        kucing.state = jalan && tinggi <= 0 ? Cat.JALAN : Cat.DUDUK;
        kucing.draw(c);
        kucing.y = tanah;
    }

    private void gambarJalan(Canvas c) {
        c.drawColor(0xFF8BC34A);
        float kanan = kiriJalan + lebarJalan;
        for (int i = 0; i < 6; i++) { // semak di pinggir jalan
            float y = (i * h / 5f + tempuh) % (h * 1.2f) - h * 0.1f;
            oval(c, kiriJalan / 2, y, 70 * s, 70 * s, 0xFF558B2F);
            oval(c, w - kiriJalan / 2, (y + h / 10f) % (h * 1.2f), 70 * s, 70 * s, 0xFF558B2F);
        }
        kotak(c, kiriJalan, 0, kanan, h, 0xFF607D8B);
        kotak(c, kiriJalan, 0, kiriJalan + 22 * s, h, 0xFFFFFFFF);
        kotak(c, kanan - 22 * s, 0, kanan, h, 0xFFFFFFFF);
        float periode = 330 * s;
        for (float y = tempuh % periode - periode; y < h; y += periode) {
            for (int i = 1; i <= 2; i++) {
                float x = kiriJalan + lebarJalan * i / 3;
                kotak(c, x - 10 * s, y, x + 10 * s, y + 160 * s, 0xFFECEFF1);
            }
        }
        for (float[] r : rintangan) rintanganAtas(c, r[0], r[1], (int) r[3]);
        for (float[] m : tikus) tikusAtas(c, m[0], m[1], m[3]);
        kendaraan(c);
        for (float[] b : peluru) {
            oval(c, b[0], b[1], 42 * s, 42 * s, 0xFFE8476A);
            garis(c, b[0] - 25 * s, b[1] - 14 * s, b[0] + 25 * s, b[1] + 14 * s, 8 * s, 0xFFFFB3C1);
        }
        for (float[] l : letupan) {
            float r = (0.4f - l[2]) * 420 * s;
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3;
                oval(c, l[0] + (float) Math.cos(a) * r, l[1] + (float) Math.sin(a) * r, 28 * s, 28 * s, 0xFFFFD54F);
            }
        }
    }

    private void kendaraan(Canvas c) {
        float x = kucing.x, y = posY;
        float miring = Math.max(-1, Math.min(1, (tujuan - x) / (300 * s)));
        oval(c, x, y, 250 * s, 45 * s, 0x40000000);
        if (mode == SEPEDA) garis(c, x - miring * 40 * s, y - 130 * s, x, y - 5 * s, 62 * s, 0xFF263238);
        kucing.x = x - 40 * s; // tengah badan digambar sedikit di kiri titik kucing
        kucing.y = y - (mode == SEPEDA ? 105 : 90) * s;
        kucing.dir = 1;
        kucing.tanpaBayangan = true;
        kucing.state = Cat.DUDUK;
        kucing.draw(c);
        kucing.x = x;
        kucing.y = y;
        if (mode == SEPEDA) {
            float naik = miring * 35 * s;
            garis(c, x - 230 * s, y - 160 * s + naik, x + 230 * s, y - 160 * s - naik, 24 * s, 0xFFE53935);
            garis(c, x - 250 * s, y - 160 * s + naik, x - 195 * s, y - 160 * s + naik * 0.8f, 40 * s, 0xFF212121);
            garis(c, x + 250 * s, y - 160 * s - naik, x + 195 * s, y - 160 * s - naik * 0.8f, 40 * s, 0xFF212121);
            garis(c, x, y - 160 * s, x - miring * 25 * s, y - 80 * s, 30 * s, 0xFFE53935);
        } else {
            garis(c, x - 250 * s, y - 70 * s, x - 250 * s, y + 5 * s, 80 * s, 0xFF212121);
            garis(c, x + 250 * s, y - 70 * s, x + 250 * s, y + 5 * s, 80 * s, 0xFF212121);
            kotak(c, x - 250 * s, y - 175 * s, x + 250 * s, y - 30 * s, 0xFFE53935);
            oval(c, x, y - 175 * s, 250 * s, 35 * s, 0xFFEF5350);
            kotak(c, x - 250 * s, y - 100 * s, x + 250 * s, y - 75 * s, 0xFFFFFFFF);
            oval(c, x - 180 * s, y - 55 * s, 38 * s, 22 * s, 0xFFFFF59D);
            oval(c, x + 180 * s, y - 55 * s, 38 * s, 22 * s, 0xFFFFF59D);
        }
    }

    private void rintanganAtas(Canvas c, float x, float y, int jenis) {
        oval(c, x, y + 75 * s, 150 * s, 40 * s, 0x40000000);
        if (jenis == 0) { // kardus
            kotak(c, x - 140 * s, y - 110 * s, x + 140 * s, y + 80 * s, 0xFFC68B59);
            kotak(c, x - 20 * s, y - 110 * s, x + 20 * s, y + 80 * s, 0xFFA1693A);
        } else if (jenis == 1) { // batu
            oval(c, x, y, 140 * s, 100 * s, 0xFF455A64);
            oval(c, x - 35 * s, y - 30 * s, 60 * s, 40 * s, 0xFF90A4AE);
        } else if (jenis == 2) { // kerucut jalan
            triangle(c, x - 110 * s, y + 70 * s, x + 110 * s, y + 70 * s, x, y - 140 * s, 0xFFFF7043);
            kotak(c, x - 55 * s, y - 25 * s, x + 55 * s, y + 10 * s, 0xFFFFFFFF);
            kotak(c, x - 140 * s, y + 60 * s, x + 140 * s, y + 90 * s, 0xFFFF7043);
        } else { // genangan
            oval(c, x, y, 160 * s, 95 * s, 0xFF29B6F6);
            oval(c, x - 40 * s, y - 25 * s, 50 * s, 22 * s, 0xFFB3E5FC);
        }
    }

    private void tikusAtas(Canvas c, float x, float y, float fase) {
        float kibas = (float) Math.sin(waktu * 14 + fase) * 45 * s;
        garis(c, x, y - 80 * s, x + kibas, y - 180 * s, 14 * s, 0xFFEFAFA0);
        oval(c, x, y, 75 * s, 110 * s, 0xFF9AA3AD);
        oval(c, x - 62 * s, y + 50 * s, 42 * s, 42 * s, 0xFFEFAFA0);
        oval(c, x + 62 * s, y + 50 * s, 42 * s, 42 * s, 0xFFEFAFA0);
        oval(c, x, y + 75 * s, 52 * s, 55 * s, 0xFFB0B8C1);
        oval(c, x - 22 * s, y + 85 * s, 11 * s, 11 * s, 0xFF212121);
        oval(c, x + 22 * s, y + 85 * s, 11 * s, 11 * s, 0xFF212121);
        oval(c, x, y + 128 * s, 14 * s, 12 * s, 0xFFE57373);
    }

    private void triangle(Canvas c, float x1, float y1, float x2, float y2, float x3, float y3, int warna) {
        android.graphics.Path jalur = new android.graphics.Path();
        jalur.moveTo(x1, y1);
        jalur.lineTo(x2, y2);
        jalur.lineTo(x3, y3);
        jalur.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(warna);
        c.drawPath(jalur, p);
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
        float k = Math.min(w, h) / 1080f;
        String atas = mode == VOLI ? "Kamu " + skor + " - " + skorLawan + " " + Cat.JENIS[jenisLawan]
                : mode == MOBIL ? "Tikus " + skor + "   Nyawa " + Math.max(0, nyawa) + "   Terbaik " + Math.max(terbaik, skor)
                : "Skor " + skor + "   Terbaik " + Math.max(terbaik, skor);
        tengah(c, atas, h * 0.09f, 50 * k);
        if (selesai) {
            String akhir = mode == VOLI ? (skor > skorLawan ? "Kamu menang!" : "Kamu kalah!")
                    : mode == MOBIL ? "Tikusnya lolos!" : "Aduh, nabrak!";
            tengah(c, akhir, h * 0.4f, 90 * k);
            tengah(c, "Ketuk untuk main lagi", h * 0.4f + 80 * k, 48 * k);
        } else if (!mulai) {
            String petunjuk = mode == VOLI ? "Sentuh lalu geser untuk bergerak"
                    : mode == SEPEDA ? "Geser jari ke kanan-kiri untuk menghindar"
                    : mode == MOBIL ? "Tahan jari untuk menembak, geser untuk membidik" : "Ketuk untuk melompat";
            tengah(c, petunjuk, h * 0.4f, 45 * k);
        }
    }

    private void tengah(Canvas c, String teks, float y, float huruf) {
        p.setTextSize(huruf);
        float x = (w - p.measureText(teks)) / 2;
        float tepi = huruf * 0.3f;
        kotak(c, x - tepi, y - huruf, x + p.measureText(teks) + tepi, y + huruf * 0.35f, 0xC8FFFFFF);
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
