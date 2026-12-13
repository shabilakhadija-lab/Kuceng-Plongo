package id.kucing.oren;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.util.SparseArray;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;
import java.util.Random;

/** Memutar suara kucing dan membacakan lawakan si badut. */
class Suara {
    static boolean nyala = true;
    private static final int[] MEONG = {R.raw.meong1, R.raw.meong2, R.raw.meong3, R.raw.meong4, R.raw.meong5};
    private static final int[] PROTES = {R.raw.protes1, R.raw.protes2};
    private static final int[] TENGKAR = {R.raw.tengkar1, R.raw.tengkar2, R.raw.tengkar3,
            R.raw.tengkar4, R.raw.tengkar5, R.raw.tengkar6};
    private final SparseArray<AudioTrack> trek = new SparseArray<>();
    private final long[] bolehLagi = new long[9];
    private final Context konteks;
    private final Random acak = new Random();
    private int giliran;
    private TextToSpeech tts;
    private boolean ttsSiap;
    private String terucap;

    Suara(Context c) {
        konteks = c.getApplicationContext();
        tts = new TextToSpeech(c.getApplicationContext(), status -> {
            if (status != TextToSpeech.SUCCESS || tts == null) return;
            ttsSiap = tts.setLanguage(new Locale("id", "ID")) >= TextToSpeech.LANG_AVAILABLE;
            tts.setPitch(1.6f);
        });
    }

    /** Dipanggil tiap bingkai: putar apa yang diminta kucing. */
    void urus(Cat cat) {
        int minta = cat.bunyi;
        cat.bunyi = 0;
        String lucu = nyala ? cat.lelucon : null;
        if (lucu != terucap) {
            terucap = lucu;
            if (ttsSiap) {
                if (lucu == null) tts.stop();
                else {
                    tts.playSilentUtterance(500, TextToSpeech.QUEUE_FLUSH, "jeda");
                    tts.speak(lucu, TextToSpeech.QUEUE_ADD, null, "lawak");
                }
            }
        }
        if (nyala && minta != 0) mainkan(minta);
    }

    private void mainkan(int jenis) {
        long kini = SystemClock.uptimeMillis();
        if (kini < bolehLagi[jenis]) return;
        // rekaman kucing asli dipakai bergantian; bunyi benda dibuat dengan hitungan
        int[] rekaman = jenis == Cat.MEONG ? MEONG : jenis == Cat.PROTES ? PROTES : jenis == Cat.TENGKAR ? TENGKAR : null;
        int kunci = jenis;
        if (rekaman != null) {
            kunci = jenis == Cat.TENGKAR ? rekaman[giliran++ % rekaman.length] : rekaman[acak.nextInt(rekaman.length)];
        }
        AudioTrack t = trek.get(kunci);
        if (t == null) {
            short[] data = rekaman != null ? muat(kunci) : Nada.bentuk(jenis);
            if (data.length == 0) return;
            t = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(Nada.HZ)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(data.length * 2)
                    .build();
            t.write(data, 0, data.length);
            trek.put(kunci, t);
        } else {
            t.stop();
            t.reloadStaticData();
        }
        t.play();
        bolehLagi[jenis] = kini + (jenis == Cat.DENGKUR ? 2000 : jenis == Cat.BOING ? 500 : 900);
    }

    /** Membaca WAV 16-bit mono dari res/raw (kepala berkas 44 byte dilewati). */
    private short[] muat(int res) {
        try (InputStream in = konteks.getResources().openRawResource(res)) {
            ByteArrayOutputStream isi = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for (int n; (n = in.read(buf)) > 0; ) isi.write(buf, 0, n);
            byte[] b = isi.toByteArray();
            short[] data = new short[Math.max(0, (b.length - 44) / 2)];
            ByteBuffer.wrap(b, 44, data.length * 2).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(data);
            return data;
        } catch (IOException e) {
            return new short[0];
        }
    }

    void tutup() {
        for (int i = 0; i < trek.size(); i++) trek.valueAt(i).release();
        trek.clear();
        if (tts != null) tts.shutdown();
        tts = null;
        ttsSiap = false;
    }
}
