package com.rf7.simplemulti;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Siaran (Broadcast sederhana): kirim satu pesan yang sama ke chat Muse
 * di beberapa akun Muse yang dipilih.
 *
 * Cara kerja: tiap akun dibuka satu per satu di activity slot-nya sendiri
 * (proses :acctN, cookie login akun itu), di balik overlay "Mengirim...",
 * lalu pesan dimasukkan ke komposer dan dikirim lewat JavaScript.
 * Hasil tiap akun dilaporkan kembali lewat setResult, lalu lanjut ke akun
 * berikutnya. Tanpa foreground service; layar Siaran harus tetap terbuka
 * sampai pengiriman selesai.
 */
public class SiaranActivity extends Activity {
    private static final int REQ_KIRIM = 101;
    private static final long TIMEOUT_MS = 40000;

    private List<AccountStore.Account> museAccounts;
    private boolean[] selected;
    private ListView listView;
    private TextView tvKosong;
    private TextView tvLabelPesan;
    private EditText etPesan;
    private Button btnKirim;
    private Button btnPilihSemua;
    private TextView tvStatus;
    private TextView tvHasil;

    private boolean sending;
    private boolean resultReceived;
    private List<AccountStore.Account> queue;
    private int currentPos;
    private int okCount;
    private int failCount;
    private StringBuilder hasil;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable timeoutTick = new Runnable() {
        @Override
        public void run() {
            if (!sending || resultReceived) return;
            resultReceived = true;
            catatHasil(queue.get(currentPos), false, "timeout");
            kirimBerikutnya();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_siaran);
        listView = (ListView) findViewById(R.id.list_siaran);
        tvKosong = (TextView) findViewById(R.id.tv_kosong_siaran);
        tvLabelPesan = (TextView) findViewById(R.id.tv_label_pesan);
        etPesan = (EditText) findViewById(R.id.et_pesan);
        btnKirim = (Button) findViewById(R.id.btn_kirim);
        btnPilihSemua = (Button) findViewById(R.id.btn_pilih_semua);
        tvStatus = (TextView) findViewById(R.id.tv_status);
        tvHasil = (TextView) findViewById(R.id.tv_hasil);

        museAccounts = new ArrayList<AccountStore.Account>();
        for (AccountStore.Account a : AccountStore.loadAll(this)) {
            if ("Muse".equals(a.site)
                    || (a.url != null && a.url.contains("muse.ai"))) {
                museAccounts.add(a);
            }
        }
        selected = new boolean[museAccounts.size()];

        if (museAccounts.isEmpty()) {
            listView.setVisibility(View.GONE);
            btnPilihSemua.setVisibility(View.GONE);
            tvLabelPesan.setVisibility(View.GONE);
            etPesan.setVisibility(View.GONE);
            btnKirim.setVisibility(View.GONE);
            tvKosong.setVisibility(View.VISIBLE);
            return;
        }
        tvKosong.setVisibility(View.GONE);
        listView.setAdapter(new SiaranAdapter());
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                if (sending) return;
                selected[pos] = !selected[pos];
                ((SiaranAdapter) listView.getAdapter()).notifyDataSetChanged();
                perbaruiTombolPilih();
            }
        });
        btnPilihSemua.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (sending) return;
                boolean semua = semuaDipilih();
                for (int i = 0; i < selected.length; i++) selected[i] = !semua;
                ((SiaranAdapter) listView.getAdapter()).notifyDataSetChanged();
                perbaruiTombolPilih();
            }
        });
        btnKirim.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mulaiKirim();
            }
        });
        perbaruiTombolPilih();
    }

    private boolean semuaDipilih() {
        for (boolean b : selected) if (!b) return false;
        return selected.length > 0;
    }

    private void perbaruiTombolPilih() {
        btnPilihSemua.setText(semuaDipilih() ? "Batalkan semua" : "Pilih semua");
    }

    private void mulaiKirim() {
        if (sending) return;
        String pesan = etPesan.getText().toString().trim();
        if (pesan.isEmpty()) {
            Toast.makeText(this, "Tulis pesannya dulu.", Toast.LENGTH_SHORT).show();
            return;
        }
        queue = new ArrayList<AccountStore.Account>();
        for (int i = 0; i < museAccounts.size(); i++) {
            if (selected[i]) queue.add(museAccounts.get(i));
        }
        if (queue.isEmpty()) {
            Toast.makeText(this, "Pilih dulu akun Muse-nya.", Toast.LENGTH_SHORT).show();
            return;
        }
        sending = true;
        currentPos = -1;
        okCount = 0;
        failCount = 0;
        hasil = new StringBuilder();
        tvHasil.setText("");
        btnKirim.setEnabled(false);
        btnPilihSemua.setEnabled(false);
        etPesan.setEnabled(false);
        kirimBerikutnya();
    }

    private void kirimBerikutnya() {
        currentPos++;
        if (currentPos >= queue.size()) {
            selesai();
            return;
        }
        AccountStore.Account a = queue.get(currentPos);
        tvStatus.setText("Mengirim " + (currentPos + 1) + " dari " + queue.size()
                + " — " + a.name + "…");
        resultReceived = false;
        try {
            String cls = "com.rf7.simplemulti.Slot"
                    + String.format("%02d", a.slot + 1) + "Activity";
            Intent it = new Intent(this, Class.forName(cls));
            it.putExtra("nama", a.name);
            it.putExtra("url", a.url);
            it.putExtra("broadcast", true);
            it.putExtra("pesan", etPesan.getText().toString());
            startActivityForResult(it, REQ_KIRIM);
            handler.postDelayed(timeoutTick, TIMEOUT_MS);
        } catch (Exception e) {
            resultReceived = true;
            catatHasil(a, false, "gagal membuka akun");
            kirimBerikutnya();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQ_KIRIM || !sending || resultReceived) return;
        handler.removeCallbacks(timeoutTick);
        resultReceived = true;
        AccountStore.Account a = queue.get(currentPos);
        if (resultCode == RESULT_OK && data != null) {
            boolean ok = "ok".equals(data.getStringExtra("hasil"));
            catatHasil(a, ok, data.getStringExtra("alasan"));
        } else {
            catatHasil(a, false, "dibatalkan");
        }
        kirimBerikutnya();
    }

    private void catatHasil(AccountStore.Account a, boolean ok, String alasan) {
        if (ok) {
            okCount++;
            hasil.append("✓ ").append(a.name).append(" — Terkirim\n");
        } else {
            failCount++;
            hasil.append("✗ ").append(a.name).append(" — ")
                    .append(alasan == null || alasan.isEmpty() ? "gagal" : alasan)
                    .append("\n");
        }
        tvHasil.setText(hasil.toString());
    }

    private void selesai() {
        sending = false;
        handler.removeCallbacks(timeoutTick);
        tvStatus.setText("Selesai — Terkirim: " + okCount + ", Gagal: " + failCount);
        btnKirim.setEnabled(true);
        btnPilihSemua.setEnabled(true);
        etPesan.setEnabled(true);
        Toast.makeText(this, "Siaran selesai — Terkirim: " + okCount
                + ", Gagal: " + failCount, Toast.LENGTH_LONG).show();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(timeoutTick);
        super.onDestroy();
    }

    private class SiaranAdapter extends ArrayAdapter<AccountStore.Account> {
        SiaranAdapter() {
            super(SiaranActivity.this, 0, museAccounts);
        }

        @Override
        public View getView(int pos, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(SiaranActivity.this)
                        .inflate(R.layout.item_siaran, parent, false);
            }
            AccountStore.Account a = getItem(pos);
            CheckBox cb = (CheckBox) convertView.findViewById(R.id.cb_pilih);
            cb.setChecked(selected[pos]);
            cb.setEnabled(!sending);
            ((TextView) convertView.findViewById(R.id.tv_nama)).setText(a.name);
            ((TextView) convertView.findViewById(R.id.tv_situs)).setText(a.site);
            return convertView;
        }
    }
}
