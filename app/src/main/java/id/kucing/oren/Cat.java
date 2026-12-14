package id.kucing.oren;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import java.util.Random;

/** Otak dan gambar si kucing. Dipakai oleh wallpaper dan layar aplikasi. */
class Cat {
    static final int DUDUK = 0, JALAN = 1, TIDUR = 2, KEJAR = 3, SENANG = 4, MAKAN = 5, ANGKAT = 6, JATUH = 7, OLAHRAGA = 8, NGETIK = 9, BERTENGKAR = 10, IKUT = 11, NDUSEL = 12, MARAH = 13;
    private float jariX, jariY, hitungSentuh, jedaDengkur;
    private boolean jariTahan, sudahNilai;
    static final int MEONG = 1, DENGKUR = 2, NYAM = 3, PROTES = 4, BOING = 5, CICIT = 6, HONK = 7, TENGKAR = 8;
    private Cat lawan;
    private int jenisLawan;
    private boolean galak;
    private float jedaTengkar;
    /** Suara yang sedang diminta; diambil oleh pemutar lalu dikosongkan. */
    int bunyi;
    private char tombolKetik;
    private String diketik = "";
    private float sisaTekan;

    static final Bitmap[] KEPALA = new Bitmap[8];
    static Bitmap topiAdat;
    static final String[] JENIS = {"Oren Imut", "Senyum Sopan", "Si Gembul", "Putih Minang", "Alien Hijau",
            "Kopi Susu", "Si Tabby", "Si Hitam"};
    /** Letak foto kepala: kiri, atas, kanan, bawah. Mata semua kucing sejajar. */
    static final float[][] LETAK = {{-157.5f, -200, 157.5f, 34}, {-112, -255, 156, 33}, {-143, -297, 154, 42},
            {-135, -232, 182, 88}, {-151, -303, 129, -1}, {-126, -160, 113, 23}, {-95, -206, 152, 14},
            {-193, -204, 122, 13}};
    /** Geser topi mengikuti tinggi kepala. */
    static final float[] TOPI = {0, -8, -28, -12, -48, -18, -6, -12};
    static final String[] BERAT = {"Langsing", "Gemuk 1", "Gemuk 2", "Gemuk 3", "Obes"};
    /** Lemak tiap kucing = jumlah makan yang belum dibakar, 0..15. */
    static final float[] LEMAK = new float[8];
    static boolean lemakBerubah;
    static int jenis;
    static final String[] BAJU = {"Tanpa baju", "Dokter", "Polisi", "Koki", "Pemadam", "Pilot",
            "Astronot", "Guru", "Raja", "Penyihir", "Bajak Laut", "Santa", "Superhero", "Ulang Tahun", "Adat Minang", "Handuk Spa", "Pekebun",
            "Kaos Santai", "Hoodie", "Kemeja Flanel", "Piyama", "Ninja", "Kelinci", "Dinosaurus", "Badut"};
    static final int BADUT = 24;
    static final String[] KATEGORI = {"Tanpa baju", "Profesi", "Cosplay", "Santai", "Adat"};
    static final int[][] ISI = {{0}, {1, 2, 3, 4, 5, 6, 7, 16}, {24, 12, 8, 9, 10, 11, 21, 22, 23},
            {17, 18, 19, 20, 13, 15}, {14}};

    static String[] namaBaju(int kategori) {
        String[] nama = new String[ISI[kategori].length];
        for (int i = 0; i < nama.length; i++) nama[i] = BAJU[ISI[kategori][i]];
        return nama;
    }
    static final String[] MAINAN = {"Bola benang", "Tikus mainan", "Tongkat bulu", "Ikan mainan", "Laser merah",
            "Bola sepak", "Kupu-kupu"};
    static final String[] MAKANAN = {"Ikan", "Makanan kucing", "Ayam goreng", "Susu", "Sosis", "Kue"};
    private int santapan;
    static int baju, mainan;
    static final String[] LELUCON = {
            "Kucing kalau jadi mahasiswa pasti IPK-nya tinggi. Soalnya kerjaannya cuma meongulang.",
            "Kucing kalau ikut organisasi pasti jadi ketua. Soalnya punya jiwa meongimpin.",
            "Kucing kalau kuliah jurusan hukum pasti jago. Soalnya suka meongadili.",
            "Kucing kalau jadi penyanyi pasti terkenal. Soalnya punya suara meowrdu.",
            "Kucing kalau buka restoran pasti laris. Soalnya jago meongolah makanan.",
            "Kucing kalau jadi dosen pasti killer. Soalnya suka kasih meongulang.",
            "Kucing kalau kerja di bank pasti sukses. Soalnya jago meongatur keuangan.",
            "Kucing kalau jadi detektif pasti hebat. Soalnya jago meongungkap kasus.",
            "Kucing kalau jadi motivator pasti laris. Soalnya suka meonginspirasi.",
            "Kucing kalau ikut debat pasti menang. Soalnya jago meongutarakan pendapat.",
            "Kucing kalau jadi wartawan pasti terkenal. Soalnya suka meongabarkan berita.",
            "Kenapa kucing kalau jatuh selalu mendarat pakai kaki? Karena kalau pakai harga diri, udah habis dari dulu.",
            "Kucing kalau masuk rumah orang nggak pernah izin. Mungkin dia pikir semua rumah itu cabang rumahnya.",
            "Kenapa kucing nggak pernah telat makan? Karena dia punya alarm sendiri bernama lapar.",
            "Apa bedanya kucing sama mantan? Kucing kalau dicuekin malah makin dicari.",
            "Kenapa kucing suka kardus? Karena rumah semahal apa pun, saingannya tetap kotak bekas paket.",
            "Kucing kalau jadi presiden, program pertamanya pasti makan gratis. Program keduanya tidur siang nasional.",
            "Kenapa kucing suka menjatuhkan barang? Karena dia ingin memastikan gravitasi masih bekerja.",
            "Kucing itu satu-satunya makhluk yang bisa bikin manusia minta maaf setelah diinjak.",
            "Kalau kucing punya CV, bagian pengalaman kerja pasti kosong. Tapi bagian keahlian: tidur, makan, menghakimi.",
            "Kenapa kucing suka menatap tembok? Mungkin lagi membaca chat yang nggak kita lihat.",
            "Kucing kalau ditanya mau ke mana, jawabnya nggak jelas. Tahu-tahu udah di tempat yang nggak boleh.",
            "Hubungan manusia dan kucing itu unik. Manusia bayar semua kebutuhan, kucing yang menentukan siapa tidur di kasur.",
            "Kucing nggak pernah insecure sama penampilannya. Bangun tidur acak-acakan aja tetap merasa paling ganteng.",
            "Kenapa kucing nggak cocok jadi satpam? Orang asing masuk malah diajak kenalan.",
            "Kucing kalau marah nggak butuh debat. Cukup membelakangi kita selama tiga jam."};
    /** Lawakan yang sedang diucapkan si badut, null kalau sedang diam. */
    String lelucon;
    private float sisaLelucon, jedaLelucon = 1;
    private int urutanLelucon;

    private void lawak() {
        bunyi = HONK;
        lelucon = LELUCON[urutanLelucon++ % LELUCON.length];
        sisaLelucon = 5 + lelucon.length() * 0.07f;
    }

    private void urusLelucon(float dt) {
        if (baju != BADUT || state == TIDUR || state == NGETIK || state == BERTENGKAR) {
            lelucon = null;
            sisaLelucon = 0;
            jedaLelucon = 1;
            return;
        }
        if (lelucon != null) {
            sisaLelucon -= dt;
            if (sisaLelucon <= 0) {
                lelucon = null;
                jedaLelucon = 9;
            }
        } else {
            jedaLelucon -= dt;
            if (jedaLelucon <= 0) lawak();
        }
    }

    int state = DUDUK;
    float x, y, targetX, targetY;
    float ballX, ballY, ballVx, ballVy;
    /** Putaran bola, fase lompatan ikan, sisa waktu mainan digenggam kucing. */
    private float putar, fase, genggam, jeda, ganti, dipegang;
    boolean ball;
    /** true = kucing melayang di home screen, boleh ke mana saja. */
    boolean bebas;
    float w, h, s = 1;
    private float t, timer = 2, jatuhKe, vy, arahY;
    float dir = 1;
    boolean tanpaBayangan; // saat naik kendaraan di mini game
    private float awalX, awalY, lalu, geser, pegangX, pegangY;
    private int sentuhan; // 0 tidak, 1 baru disentuh, 2 dielus, 3 diangkat
    private final Random acak = new Random();
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint pFoto = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private float tebalKaki = 40;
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
        return Math.abs(px - x) < 220 * s && py > y - 430 * s && py < y + 40 * s;
    }

    /** true kalau jari masih menahan kucing tanpa bergeser: saatnya membuka menu. */
    boolean tahan() {
        if (sentuhan != 1) return false;
        sentuhan = 0;
        state = DUDUK;
        timer = 6;
        return true;
    }

    void pet() {
        bunyi = state == SENANG ? DENGKUR : MEONG;
        if (baju == BADUT && lelucon == null) lawak();
        state = SENANG;
        timer = 2.5f;
        ball = false;
    }

    /** Disentuh langsung: biasanya senang, kadang manja, kadang lagi tidak mau diganggu. */
    void elus() {
        if (state == MARAH) {
            if (!sudahNilai) {
                sudahNilai = true;
                bunyi = TENGKAR;
                timer = 3.5f;
            }
            return;
        }
        if (!sudahNilai) {
            sudahNilai = true;
            if (lagiBete()) {
                marah(x);
                return;
            }
            if (acak.nextFloat() < 0.3f) {
                jariTahan = false;
                jariX = x;
                state = NDUSEL;
                timer = 3.5f;
                ball = false;
                bunyi = DENGKUR;
                jedaDengkur = 2;
                return;
            }
        }
        if (state == NDUSEL) timer = 3;
        else pet();
    }

    /** Terlalu sering disentuh, dibangunkan, atau memang lagi tidak mood. */
    private boolean lagiBete() {
        hitungSentuh++;
        float peluang = state == TIDUR ? 0.4f : 0.1f;
        return hitungSentuh > 8 || acak.nextFloat() < peluang;
    }

    private void marah(float dariX) {
        state = MARAH;
        timer = 3.5f;
        ball = false;
        genggam = 0;
        jariTahan = false;
        jariX = dariX;
        bunyi = TENGKAR;
    }

    /** Jari menyentuh atau bergeser di layar: kucing mengejarnya. */
    void ikutJari(float px, float py, boolean baru) {
        if (state == ANGKAT || state == JATUH || state == MARAH) return;
        if (baru && lagiBete()) {
            marah(px);
            return;
        }
        jariX = px;
        jariY = py;
        jariTahan = true;
        if (state != IKUT && state != NDUSEL) {
            state = IKUT;
            ball = false;
            genggam = 0;
            bunyi = MEONG;
        }
        timer = 3;
    }

    void jariLepas() {
        jariTahan = false;
    }

    /** Kejar jari lalu ndusel; atau menjauh kalau sedang marah. */
    private void urusManja(float dt) {
        float lincah = 1 - 0.12f * level();
        if (state == MARAH) {
            if (timer < 2) { // habis mencakar, pergi menjauh
                float arah = jariX > x ? -1 : (jariX < x ? 1 : -dir);
                move(clampX(x + arah * 400 * s), y, 260 * s * dt * lincah);
                dir = arah;
            } else if (jariX != x) {
                dir = jariX > x ? 1 : -1;
            }
        } else {
            float sisi = jariX >= x ? 1 : -1;
            float tx = clampX(jariX - sisi * 190 * s), ty = clampY(jariY + 130 * s);
            if (state == IKUT) {
                if (move(tx, ty, 560 * s * dt * lincah)) {
                    state = NDUSEL;
                    dir = sisi;
                    jedaDengkur = 0;
                }
                if (jariTahan) timer = 3;
            } else {
                if (jariTahan) {
                    timer = 2.5f;
                    if (Math.hypot(tx - x, ty - y) > 120 * s) state = IKUT;
                }
                jedaDengkur -= dt;
                if (jedaDengkur <= 0) {
                    bunyi = DENGKUR;
                    jedaDengkur = 2.2f;
                }
            }
        }
        if (timer <= 0) {
            if (state == MARAH) hitungSentuh = 0;
            state = DUDUK;
            timer = 5;
        }
    }

    void tidur() {
        state = TIDUR;
        timer = 20;
        ball = false;
    }

    static final int[] BATAS = {4, 8, 12, 15};

    static int level() {
        int tahap = 0;
        for (int batas : BATAS) if (LEMAK[jenis] >= batas - 0.001f) tahap++;
        return tahap;
    }

    static void lemak(float tambah) {
        float baru = Math.max(0, Math.min(15, LEMAK[jenis] + tambah));
        if (baru != LEMAK[jenis]) lemakBerubah = true;
        LEMAK[jenis] = baru;
    }

    void olahraga() {
        bunyi = MEONG;
        state = OLAHRAGA;
        timer = 12;
        ball = false;
    }

    void makan(int apa) {
        bunyi = NYAM;
        santapan = apa;
        lemak(1);
        state = MAKAN;
        timer = 4;
        ball = false;
    }

    private float minBolaY() {
        return bebas ? 90 * s : h * 0.55f;
    }

    private float maxBolaY() {
        return bebas ? h - 20 * s : h * 0.9f;
    }

    private void lontarkan(float kecepatan) {
        double a = acak.nextFloat() * Math.PI * 2;
        ballVx = (float) Math.cos(a) * kecepatan * s;
        ballVy = (float) Math.sin(a) * kecepatan * s;
    }

    void throwBall(float px, float py) {
        ball = true;
        ballX = px;
        ballY = Math.max(minBolaY(), Math.min(maxBolaY(), py));
        lontarkan(mainan == 6 ? 300 : 800);
        ballVx = Math.abs(ballVx) * (px > x ? 1 : -1);
        genggam = 0;
        jeda = 0.6f;
        state = KEJAR;
        timer = 35;
    }

    void dragToy(float px, float py) {
        float ny = Math.max(minBolaY(), Math.min(maxBolaY(), py));
        if (ball) { // geseran jari jadi lemparan
            ballVx = Math.max(-1600 * s, Math.min(1600 * s, (px - ballX) * 14));
            ballVy = Math.max(-1600 * s, Math.min(1600 * s, (ny - ballY) * 14));
        }
        ball = true;
        ballX = px;
        ballY = ny;
        genggam = 0;
        dipegang = 0.12f;
        jeda = 0.4f;
        state = KEJAR;
        timer = Math.max(timer, 20);
    }

    private void gerakMainan(float dt) {
        if (dipegang > 0) {
            dipegang -= dt;
            return;
        }
        if (genggam > 0) { // ditahan cakar, lalu lolos
            genggam -= dt;
            ballX = x + dir * 150 * s;
            ballY = y - 6 * s;
            if (genggam <= 0) {
                ballVx = dir * 900 * s;
                ballVy = (acak.nextFloat() - 0.5f) * 900 * s;
                jeda = 1.4f;
            }
            return;
        }
        float jauh = (float) Math.hypot(ballX - x, ballY - (y - 120 * s));
        ganti -= dt;
        float laju = (float) Math.hypot(ballVx, ballVy);
        if (mainan == 1) { // tikus: lari zig-zag, kabur kalau didekati
            if (ganti <= 0) {
                lontarkan(300 + acak.nextInt(300));
                ganti = 0.4f + acak.nextFloat() * 0.8f;
            }
            if (jauh < 300 * s && jeda <= 0) {
                ballVx += (ballX > x ? 1 : -1) * 900 * s * dt;
                ballVy += (ballY > y - 120 * s ? 1 : -1) * 900 * s * dt;
            }
        } else if (mainan == 6) { // kupu-kupu: terbang berkelok dan menghindar
            ballVx += (float) Math.sin(t * 3.1f) * 500 * s * dt + (acak.nextFloat() - 0.5f) * 900 * s * dt;
            ballVy += (float) Math.cos(t * 4.3f) * 500 * s * dt + (acak.nextFloat() - 0.5f) * 900 * s * dt;
            if (jauh < 460 * s) {
                float d = Math.max(1, jauh);
                ballVx += (ballX - x) / d * 2600 * s * dt;
                ballVy += (ballY - (y - 120 * s)) / d * 2600 * s * dt;
            }
            if (jauh < 190 * s) { // nyaris tertangkap: melesat ke arah yang lapang
                ballVx = (ballX < w / 2 ? 1 : -1) * 700 * s;
                ballVy = (ballY < (minBolaY() + maxBolaY()) / 2 ? 1 : -1) * 500 * s;
            }
            float tepi = 220 * s, dorong = 3400 * s * dt; // menjauh dari pinggir supaya tidak terpojok
            if (ballX < 40 * s + tepi) ballVx += dorong;
            if (ballX > w - 40 * s - tepi) ballVx -= dorong;
            if (ballY < minBolaY() + tepi) ballVy += dorong;
            if (ballY > maxBolaY() - tepi) ballVy -= dorong;
            float batas = 620 * s;
            laju = (float) Math.hypot(ballVx, ballVy);
            if (laju > batas) {
                ballVx *= batas / laju;
                ballVy *= batas / laju;
            }
        } else if (mainan == 3) { // ikan: loncat-loncat
            float lama = fase;
            fase += dt * 1.7f;
            if ((int) fase != (int) lama) lontarkan(220 + acak.nextInt(260));
        } else if (mainan == 4) { // laser: berpindah tiba-tiba
            if (ganti <= 0) {
                lontarkan(acak.nextInt(3) == 0 ? 1500 : 250);
                ganti = 0.5f + acak.nextFloat();
            }
        } else if (mainan == 2) { // tongkat bulu: berayun ke sana kemari
            ballVx += (float) Math.sin(t * 2.3f) * 1100 * s * dt;
            ballVy += (float) Math.cos(t * 1.7f) * 700 * s * dt;
            ballVx *= (float) Math.pow(0.6, dt);
            ballVy *= (float) Math.pow(0.6, dt);
        } else { // bola: menggelinding, pelan-pelan melambat tapi tidak berhenti
            ballVx *= (float) Math.pow(0.8, dt);
            ballVy *= (float) Math.pow(0.8, dt);
            if (laju < 200 * s) lontarkan(500);
        }
        ballX += ballVx * dt;
        ballY += ballVy * dt;
        putar += ballVx * dt / (35 * s) * 57.3f;
        // mantul di tepi layar
        float kiri = 40 * s, kanan = w - 40 * s;
        if (ballX < kiri) {
            ballX = kiri;
            pantul();
            ballVx = Math.abs(ballVx);
        } else if (ballX > kanan) {
            ballX = kanan;
            pantul();
            ballVx = -Math.abs(ballVx);
        }
        if (ballY < minBolaY()) {
            ballY = minBolaY();
            pantul();
            ballVy = Math.abs(ballVy);
        } else if (ballY > maxBolaY()) {
            ballY = maxBolaY();
            pantul();
            ballVy = -Math.abs(ballVy);
        }
    }

    private void pantul() {
        if (mainan == 0 || mainan == 5) bunyi = BOING;
    }

    /** Ada huruf diketik: kucing ikut duduk bekerja di atas keyboard. */
    void ketik(char huruf) {
        ketik(huruf, "");
    }

    /** teks = potongan terakhir tulisan di kolom, untuk ditampilkan di balon. */
    void ketik(char huruf, String teks) {
        if (state == ANGKAT || state == JATUH) return;
        diketik = teks;
        sentuhan = 0; // jari sedang di keyboard, bukan di kucing
        if (state != NGETIK) {
            state = NGETIK;
            ball = false;
            genggam = 0;
            // naik ke atas area keyboard supaya tidak menutupi tombol
            if (bebas) y = clampY(Math.min(y, h * 0.47f));
        }
        timer = 3;
        tombolKetik = Character.toLowerCase(huruf);
        sisaTekan = 0.22f;
    }

    /** Kucing sudah sampai di mainannya. */
    private void tangkap() {
        if (jeda > 0 || Math.abs(ballX - x) > 270 * s || Math.abs(ballY - y) > 170 * s) return;
        if (mainan == 6) return; // kupu-kupu selalu lolos
        if (mainan == 1 || mainan == 3) { // tikus dan ikan: digenggam sebentar
            genggam = mainan == 1 ? 1.6f : 0.9f;
            if (mainan == 1) bunyi = CICIT;
        } else { // bola ditendang, laser dan bulu melesat pergi
            if (mainan == 0 || mainan == 5) bunyi = BOING;
            lontarkan(850 + acak.nextInt(350));
            ballVx = Math.abs(ballVx) * (x < w / 2 ? 1 : -1);
            jeda = 0.9f;
        }
    }

    // ---- sentuhan: ketuk = pet, geser samping = elus, tarik ke atas = angkat ----
    void sentuh(float px, float py) {
        sudahNilai = false;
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
        if (sentuhan == 1 && Math.hypot(dx, dy) > Math.max(30 * s, 28)) {
            sentuhan = -dy > Math.abs(dx) ? 3 : 2;
        }
        if (sentuhan == 3) {
            state = ANGKAT;
            bunyi = PROTES;
            ball = false;
            timer = 1;
            x = clampX(px);
            y = clampY(py + 390 * s);
        } else if (sentuhan == 2) {
            geser += Math.abs(px - lalu);
            if (geser > 40 * s) {
                elus();
                geser = 0;
            }
        }
        lalu = px;
    }

    void lepas() {
        if (sentuhan == 1) elus();
        if (sentuhan == 3) {
            state = JATUH;
            vy = 0;
            jatuhKe = clampY(y + 60 * s);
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
        urusLelucon(dt);
        if (state == ANGKAT || sentuhan == 1) return;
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
        sisaTekan -= dt;
        hitungSentuh = Math.max(0, hitungSentuh - dt / 4);
        if (state == IKUT || state == NDUSEL || state == MARAH) {
            urusManja(dt);
            return;
        }
        if (state == BERTENGKAR) {
            jedaTengkar -= dt;
            if (jedaTengkar <= 0 && timer > 1.5f) {
                bunyi = TENGKAR;
                jedaTengkar = 1.1f + acak.nextFloat() * 0.6f;
            }
            if (timer <= 0) {
                state = DUDUK;
                timer = 5;
                lawan = null;
                bunyi = MEONG;
            }
            return;
        }
        if (state == NGETIK) {
            if (timer <= 0) {
                state = DUDUK;
                timer = 5;
            }
            return;
        }
        if (state == OLAHRAGA) lemak(-0.125f * dt);   // satu sesi = membakar 1,5 kali makan
        float lincah = 1 - 0.12f * level();
        arahY = 0;
        jeda -= dt;
        if (ball) gerakMainan(dt);
        if (state == KEJAR) {
            if (genggam <= 0 && move(ballX, clampY(ballY), 420 * s * dt * lincah)) tangkap();
        } else if (state == JALAN) {
            if (move(targetX, targetY, 170 * s * dt * lincah)) timer = 0;
        }
        if (timer <= 0) {
            nextMood();
            if (state != TIDUR && acak.nextInt(6) == 0) bunyi = MEONG;
        }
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

    /** Telinga berujung membulat: pangkal luar, puncak, pangkal dalam. */
    private void telinga(Canvas c, float x1, float y1, float px, float py, float x2, float y2, int warna) {
        lengkung(c, x1, y1, px, py, x2, y2, warna);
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
        float geser = TOPI[jenis];
        c.save();
        if (baju != 7 && baju != 12) c.translate(0, geser);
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
                c.translate(0, -geser);
                line(c, -100, -165 + geser / 2, 110, -100, 6, hitam);
                oval(c, 64, -117, 32, 29, hitam);
                c.translate(0, geser);
                break;
            case 11: // santa
                triangle(c, -55, -175, 85, -175, 105, -285, merah);
                line(c, -55, -172, 85, -172, 30, putih);
                oval(c, 105, -285, 24, 24, putih);
                break;
            case 12: // superhero: topeng mata
                line(c, -100, -125, -68, -118, 12, 0xFF0D47A1);
                line(c, 92, -118, 128, -125, 12, 0xFF0D47A1);
                line(c, -6, -122, 30, -122, 14, 0xFF0D47A1);
                for (float ex : new float[]{-39, 64}) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(17);
                    p.setColor(0xFF0D47A1);
                    r.set(ex - 33, -143, ex + 33, -93);
                    c.drawOval(r, p);
                }
                triangle(c, -66, -138, -90, -168, -36, -148, 0xFF0D47A1);
                triangle(c, 91, -138, 115, -168, 61, -148, 0xFF0D47A1);
                break;
            case 15: // handuk spa
                oval(c, 14, -188, 96, 36, 0xFFFFFFFF);
                oval(c, 30, -220, 48, 40, 0xFFF1F8F9);
                line(c, -60, -188, 90, -200, 7, 0xFF9ED8E0);
                break;
            case 16: // pekebun
                oval(c, 14, -176, 140, 26, 0xFFD9B45B);
                oval(c, 14, -200, 72, 40, 0xFFE8C873);
                line(c, -52, -184, 80, -184, 14, 0xFF558B2F);
                break;
            case 18: // tali hoodie
                line(c, -22, 12, -30, 62, 7, putih);
                line(c, 46, 12, 54, 62, 7, putih);
                break;
            case 20: // topi tidur
                triangle(c, -55, -176, 85, -176, -80, -270, 0xFF5C8DD6);
                line(c, -55, -174, 85, -174, 22, putih);
                oval(c, -80, -270, 18, 18, putih);
                break;
            case 21: // ikat kepala ninja
                line(c, -88, -166, 116, -166, 34, 0xFF2A2A30);
                kotak(c, -14, -180, 42, -153, 0xFFB0BEC5);
                triangle(c, -88, -168, -150, -190, -132, -140, 0xFF2A2A30);
                break;
            case 22: // telinga kelinci
                for (float ex : new float[]{-30, 58}) {
                    oval(c, ex, -250, 24, 76, putih);
                    oval(c, ex, -246, 11, 54, 0xFFFF9EBB);
                }
                line(c, -55, -182, 85, -182, 14, 0xFFFF9EBB);
                break;
            case 23: // gigi dinosaurus di tudung
                for (int i = 0; i < 4; i++) {
                    triangle(c, -48 + i * 34, -196, -20 + i * 34, -196, -34 + i * 34, -170, putih);
                }
                break;
            case 24: // badut: topi kerucut, hidung merah, kerah rumbai
                triangle(c, -32, -178, 58, -178, 13, -292, 0xFF1E88E5);
                oval(c, 3, -212, 9, 9, 0xFFFFE135);
                oval(c, 24, -240, 8, 8, 0xFFFFE135);
                oval(c, 13, -292, 18, 18, merah);
                c.translate(0, -geser);
                oval(c, 12, -66, 19, 18, 0xFFE53935);
                oval(c, 6, -72, 6, 5, 0x99FFFFFF);
                for (int i = 0; i < 7; i++) oval(c, -66 + i * 26, 14 + (i % 2) * 8, 21, 17, i % 2 == 0 ? putih : merah);
                c.translate(0, geser);
                break;
            case 13: // ulang tahun
                triangle(c, -30, -175, 60, -175, 15, -285, 0xFFFF5C8A);
                line(c, -8, -205, 38, -205, 10, emas);
                line(c, 3, -240, 27, -240, 10, 0xFF4FC3F7);
                oval(c, 15, -285, 16, 16, emas);
                break;
        }
        c.restore();
    }

    void gambarMainan(Canvas c) {
        float bx = ballX, by = ballY;
        if (mainan == 1) { // tikus, menghadap arah larinya
            float kibas = (float) Math.sin(t * 18) * 10 * s;
            c.save();
            c.translate(bx, by);
            c.scale(ballVx < 0 ? -1 : 1, 1);
            line(c, -40 * s, -20 * s, -95 * s, -45 * s + kibas, 6 * s, 0xFFEFAFA0);
            line(c, -22 * s, -6 * s, -22 * s + kibas, 4 * s, 7 * s, 0xFF6F7782);
            line(c, 22 * s, -6 * s, 22 * s - kibas, 4 * s, 7 * s, 0xFF6F7782);
            oval(c, 0, -24 * s, 50 * s, 26 * s, 0xFF9AA3AD);
            oval(c, 25 * s, -48 * s, 15 * s, 15 * s, 0xFFEFAFA0);
            oval(c, 34 * s, -28 * s, 5 * s, 5 * s, 0xFF222222);
            c.restore();
        } else if (mainan == 2) { // tongkat bulu
            float goyang = (float) Math.sin(t * 7) * 18 * s;
            line(c, bx + 130 * s, by - 280 * s, bx + goyang, by - 90 * s, 7 * s, 0xFFC8A165);
            int[] bulu = {0xFF4FC3F7, 0xFFFF5C8A, 0xFFFFD23F};
            for (int i = 0; i < 3; i++) oval(c, bx + goyang + (i - 1) * 24 * s, by - 60 * s, 14 * s, 36 * s, bulu[i]);
        } else if (mainan == 3) { // ikan melompat
            float naik = genggam > 0 ? 0 : (float) Math.abs(Math.sin(fase * Math.PI)) * 130 * s;
            float miring = genggam > 0 ? (float) Math.sin(t * 25) * 18 : (float) Math.cos(fase * Math.PI) * -28;
            c.save();
            c.translate(bx, by - 28 * s - naik);
            c.scale(ballVx < 0 ? -1 : 1, 1);
            c.rotate(miring);
            oval(c, 0, 0, 48 * s, 27 * s, 0xFF64B5F6);
            triangle(c, -35 * s, 0, -80 * s, -27 * s, -80 * s, 25 * s, 0xFF64B5F6);
            oval(c, 24 * s, -6 * s, 6 * s, 6 * s, 0xFF222222);
            c.restore();
        } else if (mainan == 4) { // laser
            oval(c, bx, by - 14 * s, 30 * s, 30 * s, 0x44FF1744);
            oval(c, bx, by - 14 * s, 13 * s, 13 * s, 0xFFFF1744);
        } else if (mainan == 5) { // bola sepak berputar
            c.save();
            c.translate(bx, by - 35 * s);
            c.rotate(putar);
            c.translate(-bx, -(by - 35 * s));
            oval(c, bx, by - 35 * s, 36 * s, 36 * s, 0xFFFFFFFF);
            oval(c, bx, by - 35 * s, 12 * s, 12 * s, 0xFF222222);
            for (int i = 0; i < 5; i++) {
                double a = Math.toRadians(i * 72 - 90);
                oval(c, bx + (float) Math.cos(a) * 27 * s, by - 35 * s + (float) Math.sin(a) * 27 * s, 7 * s, 7 * s, 0xFF222222);
            }
            c.restore();
        } else if (mainan == 6) { // kupu-kupu
            float kepak = 0.55f + 0.45f * Math.abs((float) Math.sin(t * 9)), ky = by - 62 * s;
            oval(c, bx - 26 * s * kepak, ky - 16 * s, 26 * s * kepak, 25 * s, 0xFFFF9800);
            oval(c, bx + 26 * s * kepak, ky - 16 * s, 26 * s * kepak, 25 * s, 0xFFFF9800);
            oval(c, bx - 20 * s * kepak, ky + 17 * s, 19 * s * kepak, 17 * s, 0xFFFFCA28);
            oval(c, bx + 20 * s * kepak, ky + 17 * s, 19 * s * kepak, 17 * s, 0xFFFFCA28);
            line(c, bx, ky - 24 * s, bx, ky + 28 * s, 9 * s, 0xFF4E342E);
        } else { // bola benang berputar
            c.save();
            c.translate(bx, by - 35 * s);
            c.rotate(putar);
            oval(c, 0, 0, 35 * s, 35 * s, 0xFFE8476A);
            line(c, -25 * s, -15 * s, 25 * s, 15 * s, 5 * s, 0xFFFFB3C1);
            line(c, -30 * s, 5 * s, 10 * s, 27 * s, 5 * s, 0xFFFFB3C1);
            line(c, -10 * s, -27 * s, 30 * s, -5 * s, 5 * s, 0xFFFFB3C1);
            c.restore();
        }
    }

    /** Keyboard mainan; tombol yang menyala mengikuti huruf yang diketik. */
    private void papanKetik(Canvas c, int kain, int putih) {
        final String[] baris = {"qwertyuiop", "asdfghjkl", "zxcvbnm"};
        final float[] geserBaris = {0, 20, 60};
        char tombol = tombolKetik;
        if (tombol != ' ' && tombol != '\b' && (tombol < 'a' || tombol > 'z')) tombol = (char) ('a' + tombol % 26);
        boolean tekan = sisaTekan > 0;
        kotak(c, -196, -62, 236, 66, 0xFF455A64);
        float tx = 20, ty = 45; // letak tombol yang ditekan
        p.setTextSize(21);
        for (int r = 0; r < 3; r++) {
            for (int i = 0; i < baris[r].length(); i++) {
                float kx = -188 + geserBaris[r] + i * 42, ky = -56 + r * 30;
                boolean ini = tekan && baris[r].charAt(i) == tombol;
                kotak(c, kx, ky, kx + 38, ky + 26, ini ? 0xFFFFD23F : 0xFFECEFF1);
                p.setStyle(Paint.Style.FILL);
                p.setColor(0xFF37474F);
                c.drawText(String.valueOf(baris[r].charAt(i)), kx + 13, ky + 20, p);
                if (ini) {
                    tx = kx + 19;
                    ty = ky + 13;
                }
            }
        }
        boolean hapus = tekan && tombol == '\b', spasi = tekan && tombol == ' ';
        kotak(c, 166, 4, 228, 30, hapus ? 0xFFFFD23F : 0xFFB0BEC5);
        line(c, 182, 17, 212, 17, 4, 0xFF37474F);
        triangle(c, 176, 17, 188, 10, 188, 24, 0xFF37474F);
        kotak(c, -80, 36, 120, 60, spasi ? 0xFFFFD23F : 0xFFECEFF1);
        if (hapus) {
            tx = 197;
            ty = 17;
        }
        // dua tangan: yang sebelah dengan tombol ikut menekan
        boolean kiri = tekan && tx < 20 || spasi && ((int) (t * 7) & 1) == 0;
        boolean kanan = tekan && !kiri;
        for (int sisi = 0; sisi < 2; sisi++) {
            boolean aktif = sisi == 0 ? kiri : kanan;
            float px = aktif ? tx : (sisi == 0 ? -75 : 110);
            float py = aktif ? ty - 8 : -26 + (float) Math.sin(t * 3 + sisi * 2) * 4;
            float bahu = sisi == 0 ? -60 : 90;
            line(c, bahu, -92, px, py, 34, baju == 0 ? putih : kain);
            oval(c, px, py, 24, 19, 0x55000000);
            oval(c, px, py - 1, 22, 17, putih);
            line(c, px - 7, py + 6, px - 7, py + 15, 3, 0x55000000);
            line(c, px + 7, py + 6, px + 7, py + 15, 3, 0x55000000);
        }
    }

    /** Kucing lain datang menantang. */
    void bertengkar() {
        if (state == ANGKAT || state == JATUH) return;
        jenisLawan = (jenis + 1 + acak.nextInt(JENIS.length - 1)) % JENIS.length;
        lawan = new Cat();
        state = BERTENGKAR;
        timer = 10;
        jedaTengkar = 0;
        ball = false;
        dir = 1;
        if (bebas) x = Math.max(300 * s, Math.min(w - 800 * s, x));
    }

    private void gambarTengkar(Canvas c) {
        final float xAsli = x, sAsli = s;
        final int stateAsli = state, jenisAsli = jenis, bajuAsli = baju;
        if (!bebas) { // di layar aplikasi dua kucing harus muat
            s = Math.min(s, w / 1150f);
            x = 300 * s;
        }
        final float x0 = x, sk = s;
        boolean kabur = timer < 2;
        float maju = kabur ? 0 : Math.max(0, (float) Math.sin(t * 7)) * 45 * sk;
        float balas = kabur ? 0 : Math.max(0, (float) Math.sin(t * 7 + Math.PI)) * 45 * sk;

        state = DUDUK;
        galak = true;
        dir = 1;
        x = x0 + maju;
        draw(c);

        lawan.bebas = true;
        lawan.s = sk;
        lawan.y = y;
        lawan.t = t + 1.3f;
        lawan.galak = !kabur;
        lawan.state = kabur ? JALAN : DUDUK;
        lawan.dir = kabur ? 1 : -1;
        lawan.x = x0 + 500 * sk - balas + (kabur ? (2 - timer) * 420 * sk : 0);
        jenis = jenisLawan;
        baju = 0;
        lawan.draw(c);
        jenis = jenisAsli;
        baju = bajuAsli;

        c.save();
        c.translate(x0, y);
        c.scale(sk, sk);
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(62);
        if (kabur) {
            p.setColor(0xFFFFD23F);
            c.drawText("Aku menang!", -90, -430, p);
        } else {
            boolean giliran = ((int) (t * 1.6f) & 1) == 0;
            p.setColor(0xFFFF5252);
            c.drawText(giliran ? "HSSS!" : "MIAWW!", giliran ? -100 : 420, -430, p);
            // cakaran bergantian
            boolean aku = maju > 20 * sk, dia = balas > 20 * sk;
            if (aku || dia) {
                float cx = aku ? 275 : 235, arah = aku ? 1 : -1;
                for (int i = -1; i <= 1; i++) {
                    line(c, cx - arah * 30, -150 + i * 30, cx + arah * 40, -105 + i * 30, 9, 0xFFFFFFFF);
                }
            }
            if (t % 3 < 0.9f) { // debu perkelahian
                for (int i = 0; i < 7; i++) {
                    float a = t * 9 + i * 0.9f;
                    oval(c, 250 + (float) Math.cos(a) * 90, -45 + (float) Math.sin(a * 1.3f) * 35, 40, 32, 0xCCCFD8DC);
                }
                for (int i = 0; i < 4; i++) {
                    float a = t * 5 + i * 1.6f, gx = 250 + (float) Math.cos(a) * 120, gy = -70 + (float) Math.sin(a) * 75;
                    triangle(c, gx - 15, gy + 8, gx + 15, gy + 8, gx, gy - 18, 0xFFFFD23F);
                    triangle(c, gx - 15, gy - 8, gx + 15, gy - 8, gx, gy + 18, 0xFFFFD23F);
                }
            }
        }
        c.restore();
        galak = false;
        state = stateAsli;
        x = xAsli;
        s = sAsli;
    }

    /** Untuk mini game: gerakkan animasi tanpa menjalankan kelakuan acak. */
    void animasi(float dt) {
        t += dt;
    }

    private void hidangan(Canvas c) {
        c.save();
        c.translate(0, -14);
        if (santapan == 3) { // susu
            oval(c, 112, -40, 60, 17, 0xFFFFFFFF);
        } else if (santapan == 5) { // kue
            kotak(c, 75, -75, 148, -35, 0xFFFFCC80);
            kotak(c, 75, -80, 148, -66, 0xFFF06292);
            oval(c, 112, -90, 11, 11, 0xFFD62839);
        } else if (santapan == 1) { // butiran makanan kucing
            for (int i = 0; i < 9; i++) oval(c, 76 + (i % 5) * 18 + (i / 5) * 9, -46 - (i / 5) * 13, 11, 9, i % 2 == 0 ? 0xFF8D5524 : 0xFFB5773A);
        } else if (santapan == 2) { // ayam goreng
            line(c, 122, -52, 156, -82, 13, 0xFFFFF3E0);
            oval(c, 160, -85, 11, 11, 0xFFFFF3E0);
            oval(c, 108, -48, 40, 26, 0xFFD9902F);
        } else if (santapan == 4) { // sosis
            line(c, 78, -46, 146, -56, 28, 0xFFC65B3C);
            line(c, 88, -53, 134, -60, 6, 0x66FFFFFF);
        } else { // ikan
            oval(c, 110, -52, 50, 20, 0xFF64B5F6);
            triangle(c, 82, -52, 56, -72, 56, -34, 0xFF64B5F6);
            oval(c, 138, -56, 5, 5, 0xFF222222);
        }
        c.restore();
        oval(c, 112, -22, 68, 26, santapan == 3 ? 0xFF1E88E5 : 0xFFD62839);
    }

    /** Balon berisi lawakan, dibungkus per kata. Mengembalikan tinggi balon; c boleh null untuk mengukur saja. */
    /** Isi balon di atas kucing: tulisan yang sedang diketik, lawakan, atau tidak ada. */
    String ucapan() {
        if (state == NGETIK) return diketik.trim().isEmpty() ? null : diketik;
        return lelucon;
    }

    float balon(Canvas c, String teks, float kiri, float atas, float lebar, float huruf) {
        p.setStyle(Paint.Style.FILL);
        p.setTextSize(huruf);
        java.util.List<String> baris = new java.util.ArrayList<>();
        String isi = "";
        for (String kata : teks.split(" ")) {
            String coba = isi.isEmpty() ? kata : isi + " " + kata;
            if (p.measureText(coba) > lebar - huruf * 1.6f && !isi.isEmpty()) {
                baris.add(isi);
                isi = kata;
            } else {
                isi = coba;
            }
        }
        baris.add(isi);
        float tinggi = baris.size() * huruf * 1.3f + huruf * 1.1f;
        if (c == null) return tinggi;
        r.set(kiri, atas, kiri + lebar, atas + tinggi);
        p.setColor(0xFFFFFDF5);
        c.drawRoundRect(r, huruf, huruf, p);
        p.setColor(0xFF3A2A14);
        for (int i = 0; i < baris.size(); i++) {
            c.drawText(baris.get(i), kiri + huruf * 0.8f, atas + huruf * 1.5f + i * huruf * 1.3f, p);
        }
        return tinggi;
    }

    private void ekor(Canvas c, float turun, float kibas, float tebal, int color) {
        path.reset();
        path.moveTo(-145, -110 + turun);
        path.quadTo(-245, -125 + turun, -188 + kibas, -250 + turun);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(tebal);
        p.setColor(color);
        c.drawPath(path, p);
    }

    /** Baju mengikuti bentuk badan persis, berhenti di garis pinggang. */
    private void pakaian(Canvas c, float cx, float cy, float rx, float ry, float lebar, float turun, int kain) {
        final boolean gantung = state == ANGKAT || state == JATUH;
        final int lvl = level();
        float tepi = cy + ry * 0.68f;
        c.save();
        c.clipRect(-400, -600, 400, tepi);
        if (gantung) oval(c, cx, cy + ry * 0.3f, rx * 1.08f + 3, ry * 0.66f + 3, kain);
        else oval(c, -95 * lebar, -88 - lvl * 6 + turun, 74 * lebar, 68 * (1 + 0.1f * lvl), kain);
        oval(c, cx, cy, rx + 3, ry + 3, kain);
        if (baju == 4) sabuk(c, cx, cy, rx, ry, cy + ry * 0.2f, 16, 0xFFFFD93D);
        if (baju == 10) {
            for (float gx = cx - rx * 0.7f; gx < cx + rx; gx += 42) garisTegak(c, gx, cx, cy, rx, ry, tepi, 13, 0xFFF4F4F4);
        }
        if (baju == 19) { // flanel kotak-kotak
            for (float gx = cx - rx + 26; gx < cx + rx; gx += 44) garisTegak(c, gx, cx, cy, rx, ry, tepi, 12, 0x55202020);
            for (float gy = cy - ry + 24; gy < tepi; gy += 36) sabuk(c, cx, cy, rx, ry, gy, 9, 0x55FFF3C4);
        }
        if (baju == 20) { // piyama bintik
            for (int i = 0; i < 18; i++) {
                float gx = cx - rx * 0.85f + (i % 6) * rx * 0.34f + (i / 6) * 14;
                float gy = cy - ry * 0.55f + (i / 6) * ry * 0.45f;
                float u = (gx - cx) / (rx - 8), v = (gy - cy) / (ry - 8);
                if (u * u + v * v < 1) oval(c, gx, gy, 7, 7, 0xFFFFFFFF);
            }
        }
        if (baju == BADUT) { // bintik warna-warni
            final int[] warna = {0xFFE53935, 0xFF1E88E5, 0xFF43A047};
            for (int i = 0; i < 15; i++) {
                float gx = cx - rx * 0.85f + (i % 5) * rx * 0.42f + (i / 5) * 18;
                float gy = cy - ry * 0.5f + (i / 5) * ry * 0.46f;
                float u = (gx - cx) / (rx - 14), v = (gy - cy) / (ry - 14);
                if (u * u + v * v < 1) oval(c, gx, gy, 14, 14, warna[(i + i / 5) % 3]);
            }
        }
        if (baju == 17) { // kaos bergambar hati
            float hx = cx - rx * 0.5f, hy = cy - ry * 0.1f;
            oval(c, hx - 13, hy, 15, 15, 0xFFFFFFFF);
            oval(c, hx + 13, hy, 15, 15, 0xFFFFFFFF);
            triangle(c, hx - 27, hy + 5, hx + 27, hy + 5, hx, hy + 36, 0xFFFFFFFF);
        }
        if (baju == 18) line(c, cx - rx * 0.55f, cy + ry * 0.3f, cx + rx * 0.2f, cy + ry * 0.3f, 30, 0x30000000);
        if (baju == 16) line(c, cx - rx * 0.5f, cy + ry * 0.2f, cx + rx * 0.3f, cy + ry * 0.25f, ry * 0.5f, 0xFF8D6E63);
        if (baju == 21) sabuk(c, cx, cy, rx, ry, cy + ry * 0.32f, 18, 0xFFC62828);
        if (baju == 22) oval(c, cx - rx * 0.3f, cy + ry * 0.15f, rx * 0.4f, ry * 0.35f, 0xFFFFF5F7);
        // pinggiran bawah
        sabuk(c, cx, cy, rx, ry, tepi - 5, 11, 0x38000000);
        c.restore();
        if (baju == 1 || baju == 2 || baju == 5 || baju == 11 || baju == 20) {
            int kancing = baju == 1 ? 0xFF78909C : baju == 11 || baju == 20 ? 0xFFFFFFFF : 0xFFFFD23F;
            for (int i = 0; i < 3; i++) oval(c, cx - rx * 0.45f + i * rx * 0.3f, cy + ry * 0.14f, 8, 8, kancing);
        }
        if (baju == 23) { // duri punggung dinosaurus
            for (int i = 0; i < 5; i++) {
                double sudut = Math.toRadians(215 + i * 17);
                float px = cx + (float) Math.cos(sudut) * rx, py = cy + (float) Math.sin(sudut) * ry;
                triangle(c, px - 20, py + 8, px + 20, py - 4, px - 12, py - 34, 0xFFFFCA28);
            }
        }
        if (lvl >= 3) { // sedikit kerutan karena kekenyangan
            for (int i = 0; i < 2; i++) {
                float gx = cx - rx * 0.15f + i * 40;
                line(c, gx, tepi - 16, gx + 20, tepi - 40, 4, 0x2A000000);
            }
        }
    }

    /** Garis mendatar yang tidak keluar dari badan. */
    private void sabuk(Canvas c, float cx, float cy, float rx, float ry, float gy, float tebal, int warna) {
        float v = (gy - cy) / (ry + 3);
        float setengah = (rx + 3) * (float) Math.sqrt(Math.max(0, 1 - v * v)) - tebal / 2;
        if (setengah > 0) line(c, cx - setengah, gy, cx + setengah, gy, tebal, warna);
    }

    /** Garis tegak yang tidak keluar dari badan. */
    private void garisTegak(Canvas c, float gx, float cx, float cy, float rx, float ry, float tepi, float tebal, int warna) {
        float u = (gx - cx) / (rx + 3);
        float setengah = (ry + 3) * (float) Math.sqrt(Math.max(0, 1 - u * u)) - tebal / 2;
        float bawah = Math.min(cy + setengah, tepi - tebal / 2);
        if (setengah > 0 && bawah > cy - setengah) line(c, gx, cy - setengah, gx, bawah, tebal, warna);
    }

    private void kaki(Canvas c, float kx, float ayun, int warna) {
        float ujung = kx + ayun * 32, angkat = Math.max(0, ayun) * 14;
        line(c, kx, -90, ujung, -20 - angkat, tebalKaki, warna);
        oval(c, ujung + 8, -14 - angkat, 29, 18, warna);
        line(c, ujung + 14, -12 - angkat, ujung + 14, -1 - angkat, 3, 0x40000000);
        line(c, ujung + 27, -13 - angkat, ujung + 27, -4 - angkat, 3, 0x40000000);
    }

    /** Digendong di tengkuk: badan, tangan, kaki, dan ekor menjuntai ke bawah. */
    private void gantung(Canvas c, int putih, int bayang, int corak, int ujungEkor, int warnaEkor, int kain) {
        final int lvl = level();
        final float lebar = 1 + 0.25f * lvl;
        float ayun = (float) Math.sin(t * 3);
        float rx = 80 * lebar, ry = 122 + 2 * lvl, cy = -92;
        float tebal = 38 + 4 * lvl;
        final int garis = 0x50000000;

        // ekor lemas
        path.reset();
        path.moveTo(-rx * 0.5f, -10);
        path.quadTo(-rx - 85, 25, -rx * 0.75f - 40 + ayun * 18, 90);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeWidth(36);
        p.setColor(warnaEkor);
        c.drawPath(path, p);
        oval(c, -rx * 0.75f - 40 + ayun * 18, 90, 18, 18, ujungEkor);
        if (baju == 12) triangle(c, 0, -230, -rx - 90, 5 + ayun * 12, rx + 90, 5 - ayun * 12, 0xFFD62839);

        // kaki belakang menjuntai panjang
        for (int sisi = -1; sisi <= 1; sisi += 2) {
            float ux = sisi * rx * 0.66f + ayun * 11, uy = 78 + sisi * ayun * 6;
            line(c, sisi * rx * 0.48f, -5, ux, uy, tebal + 14, garis);
            line(c, sisi * rx * 0.48f, -5, ux, uy, tebal + 8, sisi < 0 ? bayang : putih);
            telapak(c, ux, uy + 7, sisi < 0 ? bayang : putih);
        }

        // leher yang tertarik karena diangkat di tengkuk
        line(c, 0, -255, 0, -180, 92 + 14 * lvl, baju == 0 ? putih : kain);

        // badan memanjang, perut melorot
        oval(c, 0, cy + ry * 0.3f, rx * 1.08f, ry * 0.66f, putih);
        oval(c, 0, cy, rx, ry, putih);
        oval(c, 0, cy + ry * 0.35f, rx * 0.62f, ry * 0.45f, 0x22FFFFFF);
        if (jenis == 2 || jenis == 6) {
            for (int i = 0; i < 3; i++) line(c, -rx * 0.9f, cy - 20 + i * 36, -rx * 0.45f, cy - 6 + i * 36, 14, corak);
        } else if (jenis == 0 || jenis == 1 || jenis == 5) {
            oval(c, -rx * 0.55f, cy + 5, rx * 0.34f, ry * 0.3f, corak);
        }
        if (baju != 0) pakaian(c, 0, cy, rx, ry, lebar, 0, kain);

        // tangan menjuntai dari pundak, telapak ke bawah
        for (int sisi = -1; sisi <= 1; sisi += 2) {
            float ux = sisi * rx * 0.46f + ayun * 8, uy = -38 - sisi * ayun * 6;
            float px = sisi * rx * 0.74f, py = -165;
            line(c, px, py, ux, uy, tebal + 6, garis);
            line(c, px, py, ux, uy, tebal, baju == 0 ? putih : kain);
            line(c, (px + ux) / 2, (py + uy) / 2, ux, uy, tebal - 3, putih);
            oval(c, ux, uy + 7, 27, 25, garis);
            telapak(c, ux, uy + 6, putih);
        }
    }

    /** Telapak kaki yang menghadap ke bawah, dengan garis jari. */
    private void telapak(Canvas c, float px, float py, int warna) {
        oval(c, px, py, 24, 22, warna);
        line(c, px - 8, py + 8, px - 8, py + 18, 3, 0x55000000);
        line(c, px + 8, py + 8, px + 8, py + 18, 3, 0x55000000);
    }

    void draw(Canvas c) {
        if (state == BERTENGKAR) {
            gambarTengkar(c);
            return;
        }
        final int pink = 0xFFFF7B93;
        boolean lari = state == OLAHRAGA;
        boolean jalan = state == JALAN || state == KEJAR || state == IKUT || state == MARAH && timer < 2 || lari;
        final boolean sangar = galak || state == MARAH;
        boolean angkat = state == ANGKAT || state == JATUH;
        boolean panjat = jalan && Math.abs(arahY) > 0.7f;
        boolean tidur = state == TIDUR;
        // warna badan tiap kucing: badan, bayangan, corak, ujung ekor, telinga
        final int[][] asli = {
                {0xFFF6EAD6, 0xFFE4D3B8, 0xFFE0A465, 0xFFC9854A, 0xFFDFA76C},
                {0xFFEDE4DA, 0xFFD5C9BC, 0xFF3A302C, 0xFF2A221F, 0xFFD5C9BC},
                {0xFFF1EBF2, 0xFFD9D0DC, 0xFF2B2630, 0xFF2B2630, 0xFFD9D0DC},
                {0xFFEDE9E2, 0xFFD6D0C6, 0xFFE4DED4, 0xFFD6D0C6, 0xFFE4DED4},
                {0xFFA9CE45, 0xFF8CB233, 0xFF7FA62B, 0xFF6F9422, 0xFFA9CE45},
                {0xFFE6E2DA, 0xFFCBC5B9, 0xFF75654F, 0xFF584A39, 0xFF7D6C55},
                {0xFF9A8266, 0xFF7F6950, 0xFF55432F, 0xFF453625, 0xFF9A8266},
                {0xFF2D2826, 0xFF1F1B1A, 0xFF3B3533, 0xFF3B3533, 0xFF2D2826}};
        final int[] w_ = asli[jenis];
        final int putih = w_[0], bayang = w_[1], oren = w_[2], ujungEkor = w_[3];
        final int lvl = level();
        final float lebar = 1 + 0.1f * lvl;
        float irama = t * (state == KEJAR ? 16 : 9);
        float ayun = jalan ? (float) Math.sin(irama) : angkat ? (float) Math.sin(t * 5) * 0.3f : 0;
        float lompat = jalan ? Math.abs(ayun) * 12
                : state == SENANG ? Math.abs((float) Math.sin(t * 8)) * 22 : 0;
        float napas = (float) Math.sin(t * 2) * 3;

        if (state == NGETIK) dir = 1;
        c.save();
        c.translate(x, y);
        c.scale(s, s);
        if (lari) { // treadmill
            kotak(c, -235, -6, 215, 28, 0xFF37474F);
            for (int i = 0; i < 8; i++) {
                float gx = -225 + (i * 55 + 440 - (t * 260) % 440) % 420;
                line(c, gx, 2, gx + 18, 20, 6, 0xFF90A4AE);
            }
            line(c, 205, 0, 225, -140, 14, 0xFF78909C);
            line(c, 225, -140, 180, -150, 14, 0xFF78909C);
        } else if (!angkat && !panjat && !tanpaBayangan) {
            oval(c, 0, 4, (180 - lompat) * lebar, 22, 0x33000000);
        }
        c.save();
        c.scale(dir, 1);
        c.translate(0, -lompat);
        if (panjat) { // memanjat: badan menghadap atas atau bawah
            c.translate(0, -180);
            c.rotate(arahY < 0 ? -55 : 55);
            c.translate(0, 180);
        }

        float kibas = (float) Math.sin(t * (tidur ? 1 : 4)) * 28;
        float turun = tidur ? 45 : 0;
        float rx = 132 * lebar, ry = (74 + napas) * (1 + 0.16f * lvl);
        float cy = -112 - (ry - 74) * 0.72f + turun;
        tebalKaki = 40 + 4 * lvl;

        final int[] warnaBaju = {0, 0xFFFFFFFF, 0xFF1F3A93, 0xFFF4F4F4, 0xFFC0392B, 0xFF22304A,
                0xFFE8ECF0, 0xFF5B8C5A, 0xFF8E2C8E, 0xFF3B2A78, 0xFF3A3A3A, 0xFFC62828, 0xFF1E63D6, 0xFFFF8FB1,
                0xFF7A1631, 0xFF9ED8E0, 0xFF558B2F,
                0xFFFF7043, 0xFF7E57C2, 0xFFC0392B, 0xFF90CAF9, 0xFF2A2A30, 0xFFFFD1DC, 0xFF66BB6A, 0xFFFFE135};
        final int kain = baju == 0 ? putih : warnaBaju[baju];
        final int warnaEkor = jenis == 2 || jenis == 1 ? oren : putih;

        if (angkat) {
            gantung(c, putih, bayang, oren, ujungEkor, warnaEkor, kain);
        } else {
        // ekor melengkung, ikut mundur kalau badan membesar
        c.save();
        c.translate(-(rx - 132) * 0.4f, 0);
        ekor(c, turun, kibas, 46, bayang);
        ekor(c, turun, kibas, sangar ? 62 : 36, warnaEkor);
        oval(c, -188 + kibas, -250 + turun, 19, 19, ujungEkor);
        c.restore();

        if (!tidur) {
            kaki(c, -100, -ayun, bayang);
            kaki(c, 35, ayun, bayang);
        }
        if (baju == 12) { // jubah superhero
            float kepak = (float) Math.sin(t * 6) * 15;
            triangle(c, 20, -170 - lvl * 22 + turun, -235 - lvl * 14, -135 + turun + kepak, -150, -30 + turun / 2, 0xFFD62839);
        }
        // badan berbulu, ukurannya sesuai berat
        oval(c, -95 * lebar, -88 - lvl * 6 + turun, 72 * lebar, 66 * (1 + 0.1f * lvl), bayang);
        oval(c, -40, cy, rx, ry, putih);
        oval(c, -30, cy + ry * 0.4f, rx * 0.76f, ry * 0.5f, 0x22FFFFFF);
        if (jenis == 0) {
            oval(c, -40 - 50 * lebar, cy - ry * 0.48f, 52 * lebar, 30, oren);
            oval(c, -5, cy - ry * 0.76f, 30, 15, oren);
        } else if (jenis == 1 || jenis == 5) {
            oval(c, -40 - 55 * lebar, cy - ry * 0.44f, 68 * lebar, 38, oren);
        } else if (jenis == 2 || jenis == 6) {
            for (int i = 0; i < 3; i++) {
                float gx = -40 - (100 - i * 36) * lebar;
                line(c, gx, cy - ry * 0.65f, gx - 24, cy + ry * 0.2f, 15, oren);
            }
        }
        if (sangar) { // bulu punggung berdiri
            for (int i = 0; i < 7; i++) {
                double sudut = Math.toRadians(198 + i * 17);
                float px = -40 + (float) Math.cos(sudut) * rx, py = cy + (float) Math.sin(sudut) * ry;
                triangle(c, px - 24, py + 14, px + 24, py + 6, px - 16, py - 44, putih);
            }
        }
        if (baju != 0) pakaian(c, -40, cy, rx, ry, lebar, turun, kain);

        if (!tidur) {
            kaki(c, -135, ayun, putih);
            kaki(c, 0, -ayun, putih);
            if (baju != 0) { // lengan baju
                line(c, -135, -90, -135 + ayun * 18, -52, tebalKaki + 4, kain);
                line(c, 0, -90, -ayun * 18, -52, tebalKaki + 4, kain);
            }
        } else {
            oval(c, 30, -18, 34, 18, putih);
            oval(c, 95, -18, 34, 18, putih);
        }
        float dada = 68 + 5 * lvl;
        c.save();
        if (baju != 0) c.clipRect(-400, -600, 400, cy + ry * 0.68f);
        oval(c, 40, -106 - lvl * 14 + turun, dada + 2, dada, kain);
        c.restore();
        if (baju == 0) { // jumbai bulu di dada
            for (int i = 0; i < 4; i++) triangle(c, 5 + i * 22, -70 - lvl * 9 + turun, 30 + i * 22, -70 - lvl * 9 + turun, 16 + i * 22, -38 - lvl * 9 + turun, putih);
        }
        if (lvl >= 3 && baju == 0) oval(c, 68, -92 - lvl * 12 + turun, 56 + lvl * 8, 24, bayang); // dagu lipat

        }

        // kepala dari foto
        c.save();
        if (angkat) {
            c.translate(0, -235);
            c.rotate((float) Math.sin(t * 3) * 3);
        } else {
            c.translate(65, (tidur ? -55 : state == MAKAN ? -95 + Math.abs((float) Math.sin(t * 9)) * 22 : -125) + napas - lvl * 12 + (state == NGETIK && sisaTekan > 0 ? 6 : 0));
            if (state == NDUSEL) { // menggesek-gesekkan kepala
                c.translate(26 + (float) Math.sin(t * 7) * 20, (float) Math.cos(t * 7) * 8);
                c.rotate(14 + (float) Math.sin(t * 5) * 14);
            } else {
                c.rotate(tidur ? 14 : state == SENANG ? (float) Math.sin(t * 4) * 8 : ayun * 4);
            }
        }
        if (jenis == 3) {
            telinga(c, -92, -130, -100, -232, -22, -182, w_[4]);
            telinga(c, 118, -130, 130, -232, 50, -182, w_[4]);
            oval(c, 14, -108, 94, 88, 0xFFD9D3CB);
        } else if (jenis == 5) { // dahi dan telinga yang tertutup tulisan di foto asli
            telinga(c, -86, -138, -96, -250, -14, -188, 0xFF6B6048);
            telinga(c, 112, -138, 122, -250, 40, -188, 0xFF6B6048);
            oval(c, 13, -116, 94, 80, 0xFF6B6048);
            triangle(c, 13, -196, -16, -112, 42, -112, putih);
        }
        if (baju == 18 || baju == 23) {
            oval(c, 12, -112 + TOPI[jenis] / 2, 168, 128 - TOPI[jenis] / 2, baju == 18 ? 0xFF6A45A8 : 0xFF4CA350);
        }
        if (baju == BADUT) {
            final int[] rambut = {0xFFE53935, 0xFFFF9800, 0xFF43A047, 0xFF1E88E5, 0xFF8E24AA};
            float atas = TOPI[jenis] / 2;
            for (int i = 0; i < 5; i++) {
                double a = Math.toRadians(150 + i * 17);
                float gx = (float) Math.cos(a) * 138, gy = -108 + atas + (float) Math.sin(a) * 118;
                oval(c, 12 + gx, gy, 40, 40, rambut[i]);
                oval(c, 12 - gx, gy, 40, 40, rambut[i]);
            }
        }
        Bitmap kepala = KEPALA[jenis];
        if (kepala != null) {
            float[] l = LETAK[jenis];
            r.set(l[0], l[1], l[2], l[3]);
            c.drawBitmap(kepala, null, r, pFoto);
        }
        // penutup kepala Minang: bawaan Putih Minang, atau kostum untuk semua
        if (topiAdat != null && (baju == 14 || (baju == 0 && jenis == 3))) {
            float geser = TOPI[jenis] - (jenis == 3 ? 0 : 12);
            r.set(-200, -262 + geser, 228, -78 + geser);
            c.drawBitmap(topiAdat, null, r, p);
        }
        aksesori(c);
        if (sangar) {
            int alis = jenis == 7 ? 0xFFFFE0B2 : 0xFF2A140C;
            line(c, -80, -164, -12, -136, 15, alis);
            line(c, 104, -164, 38, -136, 15, alis);
            if (((int) (t * 3) & 1) == 0) {
                oval(c, 12, -30, 30, 24, 0xFF4A0E12);
                oval(c, 12, -18, 17, 9, 0xFFE57373);
                triangle(c, -10, -46, 4, -48, -3, -26, 0xFFFFFFFF);
                triangle(c, 20, -48, 34, -46, 27, -26, 0xFFFFFFFF);
            }
        }
        if (lari) { // keringat
            float tetes = (t * 90) % 60;
            oval(c, -105, -120 + tetes, 9, 14, 0xFF81D4FA);
            oval(c, 135, -90 + tetes, 9, 14, 0xFF81D4FA);
        }
        if (baju == 12) oval(c, 10, 38, 22, 22, 0xFFFFD23F);
        c.restore();
        if (state == NGETIK) {
            if (dir < 0) c.scale(-1, 1); // huruf di keyboard tidak boleh terbalik
            papanKetik(c, kain, putih);
            if (dir < 0) c.scale(-1, 1);
        }
        if (state == MAKAN) {
            c.save();
            c.translate(45, 0);
            hidangan(c);
            c.restore();
        }
        c.restore();

        p.setStyle(Paint.Style.FILL);
        p.setTextSize(52);
        if (tidur) {
            p.setColor(0xFFFFFFFF);
            c.drawText("Zzz", 130, -250 - (t * 20 % 40), p);
        }
        if (state == NDUSEL || state == MARAH) {
            p.setStyle(Paint.Style.FILL);
            p.setTextSize(52);
            p.setColor(state == MARAH ? 0xFFFF5252 : 0xFFFF7BA5);
            String ucap = state == MARAH ? (timer > 2 ? "Jangan pegang!" : "Hmph!") : ((int) (t / 1.4f) % 2 == 0 ? "Prrr~" : "Cup! Cup!");
            c.drawText(ucap, -150, -440, p);
            if (state == MARAH && timer > 2.3f && (int) (t * 6) % 2 == 0) { // cakaran
                for (int i = 0; i < 3; i++) line(c, 190 + i * 24, -190, 250 + i * 24, -90, 9, 0xFFFFFFFF);
            }
        }
        if (state == MAKAN || state == ANGKAT || lari) {
            p.setColor(0xFFFFFFFF);
            String kata = state == ANGKAT ? "Meong!" : lari ? "Semangat!" : lvl == 0 ? "Nyam nyam!" : BERAT[lvl] + "!";
            c.drawText(kata, angkat ? -80 : -130, angkat ? -595 : -430, p);
        }
        if (state == SENANG || state == NDUSEL) {
            for (int i = 0; i < 3; i++) {
                float naik = (t * 70 + i * 40) % 120;
                float hx = -110 + i * 110, hy = -330 - naik;
                oval(c, hx - 11, hy, 13, 13, pink);
                oval(c, hx + 11, hy, 13, 13, pink);
                triangle(c, hx - 23, hy + 5, hx + 23, hy + 5, hx, hy + 32, pink);
            }
        }
        c.restore();
        if (ball && !bebas) gambarMainan(c);
    }
}
