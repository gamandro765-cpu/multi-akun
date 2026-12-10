package com.rf7.simplemulti;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.List;

/** Layar utama: daftar akun. Ketuk = buka, tekan lama = ubah / hapus. */
public class MainActivity extends Activity {
    private List<AccountStore.Account> accounts;
    private AccountAdapter adapter;
    private ListView listView;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        listView = (ListView) findViewById(R.id.list_akun);
        emptyView = (TextView) findViewById(R.id.tv_kosong);
        Button btnTambah = (Button) findViewById(R.id.btn_tambah);
        btnTambah.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tambahAkun();
            }
        });
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int pos, long id) {
                bukaAkun(accounts.get(pos));
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int pos, long id) {
                menuAkun(accounts.get(pos));
                return true;
            }
        });
        refreshList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshList();
    }

    private void refreshList() {
        accounts = AccountStore.loadAll(this);
        // Adapter selalu dibuat ulang dari daftar terbaru: AccountStore.loadAll()
        // mengembalikan list baru tiap dipanggil, jadi kalau adapter lama dipakai
        // terus, daftar yang tampil jadi basi (akun baru tidak muncul, dan posisi
        // ketuk bisa membuka akun yang salah).
        adapter = new AccountAdapter();
        listView.setAdapter(adapter);
        emptyView.setVisibility(accounts.isEmpty() ? View.VISIBLE : View.GONE);
        listView.setVisibility(accounts.isEmpty() ? View.GONE : View.VISIBLE);
    }

    private void tambahAkun() {
        int slot = AccountStore.firstFreeSlot(this);
        if (slot < 0) {
            Toast.makeText(this, "Sudah 50 akun, hapus dulu satu akun.",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        showAccountDialog(slot, null);
    }

    /**
     * Dialog tambah / ubah akun: nama + pilihan situs.
     * Situs bawaan URL-nya otomatis dari daftar (kolom URL disembunyikan,
     * user cukup isi nama). Kolom URL hanya muncul kalau pilih "URL Custom".
     */
    private void showAccountDialog(final int slot, final AccountStore.Account existing) {
        LayoutInflater inflater = LayoutInflater.from(this);
        View view = inflater.inflate(R.layout.dialog_account, null);
        final EditText etNama = (EditText) view.findViewById(R.id.et_nama);
        final Spinner spSitus = (Spinner) view.findViewById(R.id.sp_situs);
        final View layoutUrl = view.findViewById(R.id.layout_url);
        final EditText etUrl = (EditText) view.findViewById(R.id.et_url);

        ArrayAdapter<String> spAdapter = new SiteSpinnerAdapter();
        spSitus.setAdapter(spAdapter);

        int initialPos = 0;
        if (existing != null) {
            etNama.setText(existing.name);
            for (int i = 0; i < Sites.SITES.length; i++) {
                if (Sites.SITES[i][0].equals(existing.site)) {
                    initialPos = i;
                    break;
                }
            }
            spSitus.setSelection(initialPos);
            if (initialPos == Sites.customIndex()) {
                etUrl.setText(existing.url);
            }
        }
        // Tampilan awal: kolom URL hanya untuk URL Custom.
        if (initialPos == Sites.customIndex()) {
            layoutUrl.setVisibility(View.VISIBLE);
            etUrl.setEnabled(true);
        } else {
            layoutUrl.setVisibility(View.GONE);
        }
        spSitus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                if (pos == Sites.customIndex()) {
                    layoutUrl.setVisibility(View.VISIBLE);
                    etUrl.setEnabled(true);
                    if (existing == null) etUrl.setText("");
                    etUrl.requestFocus();
                } else {
                    // Situs bawaan: URL otomatis, kolom link disembunyikan.
                    layoutUrl.setVisibility(View.GONE);
                    etUrl.setText(Sites.SITES[pos][1]);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle(existing == null ? "Tambah Akun" : "Ubah Akun");
        b.setView(view);
        b.setPositiveButton("Simpan", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface d, int which) {
                String nama = etNama.getText().toString().trim();
                if (nama.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Nama akun wajib diisi.",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                int pos = spSitus.getSelectedItemPosition();
                String site = Sites.SITES[pos][0];
                String url;
                if (pos == Sites.customIndex()) {
                    url = etUrl.getText().toString().trim();
                    if (url.isEmpty()) {
                        Toast.makeText(MainActivity.this, "URL wajib diisi.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (!url.startsWith("http://") && !url.startsWith("https://")) {
                        url = "https://" + url;
                    }
                } else {
                    // Situs bawaan: URL selalu dari daftar, bukan dari kolom.
                    url = Sites.SITES[pos][1];
                }
                AccountStore.Account saved =
                        new AccountStore.Account(slot, nama, site, url);
                AccountStore.save(MainActivity.this, saved);
                refreshList();
                Toast.makeText(MainActivity.this, "Akun disimpan.",
                        Toast.LENGTH_SHORT).show();
                // Akun baru: langsung buka sesi login situsnya di WebView,
                // tanpa harus mengetuk akunnya lagi di daftar.
                if (existing == null) {
                    bukaAkun(saved);
                }
            }
        });
        b.setNegativeButton("Batal", null);
        b.show();
    }

    private void menuAkun(final AccountStore.Account a) {
        new AlertDialog.Builder(this)
                .setTitle(a.name)
                .setItems(new String[]{"Buka", "Ubah Akun", "Hapus Akun"},
                        new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface d, int which) {
                                if (which == 0) {
                                    bukaAkun(a);
                                } else if (which == 1) {
                                    showAccountDialog(a.slot, a);
                                } else {
                                    konfirmasiHapus(a);
                                }
                            }
                        })
                .show();
    }

    private void konfirmasiHapus(final AccountStore.Account a) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus akun?")
                .setMessage("Akun \"" + a.name + "\" akan dihapus dari daftar. " +
                        "Login di situsnya tidak ikut terhapus, cuma pintasannya saja.")
                .setPositiveButton("Hapus", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        AccountStore.delete(MainActivity.this, a.slot);
                        refreshList();
                        Toast.makeText(MainActivity.this, "Akun dihapus.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    /** Buka akun di activity slot-nya (proses sendiri, cookie terpisah). */
    private void bukaAkun(AccountStore.Account a) {
        try {
            String cls = "com.rf7.simplemulti.Slot"
                    + String.format("%02d", a.slot + 1) + "Activity";
            Intent it = new Intent(this, Class.forName(cls));
            it.putExtra("nama", a.name);
            it.putExtra("url", a.url);
            startActivity(it);
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka akun.", Toast.LENGTH_SHORT).show();
        }
    }

    private class AccountAdapter extends ArrayAdapter<AccountStore.Account> {
        AccountAdapter() {
            super(MainActivity.this, 0, accounts);
        }

        @Override
        public View getView(int pos, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_account, parent, false);
            }
            AccountStore.Account a = getItem(pos);
            ((TextView) convertView.findViewById(R.id.tv_nama)).setText(a.name);
            ((TextView) convertView.findViewById(R.id.tv_situs))
                    .setText(a.site + "  •  " + a.url);
            bindLogo(MainActivity.this,
                    (ImageView) convertView.findViewById(R.id.iv_logo),
                    (TextView) convertView.findViewById(R.id.tv_huruf), a.site);
            return convertView;
        }
    }

    /** Tampilkan logo situs; kalau tidak ada, tampilkan huruf di kotak warna. */
    static void bindLogo(Context ctx, ImageView iv, TextView tvHuruf, String siteName) {
        int resId = Sites.logoResId(ctx, siteName);
        if (resId != 0) {
            iv.setImageResource(resId);
            iv.setVisibility(View.VISIBLE);
            tvHuruf.setVisibility(View.GONE);
        } else {
            iv.setVisibility(View.GONE);
            tvHuruf.setVisibility(View.VISIBLE);
            String huruf = "?";
            if (siteName != null && !siteName.isEmpty()) {
                huruf = siteName.substring(0, 1).toUpperCase();
            }
            tvHuruf.setText(huruf);
            GradientDrawable bg = new GradientDrawable();
            bg.setShape(GradientDrawable.RECTANGLE);
            float d = ctx.getResources().getDisplayMetrics().density;
            bg.setCornerRadius(8 * d);
            bg.setColor(Sites.fallbackColor(siteName));
            tvHuruf.setBackground(bg);
        }
    }

    /** Adapter spinner situs: tiap baris menampilkan logo + nama situs. */
    private class SiteSpinnerAdapter extends ArrayAdapter<String> {
        SiteSpinnerAdapter() {
            super(MainActivity.this, 0, Sites.names());
        }

        @Override
        public View getView(int pos, View convertView, ViewGroup parent) {
            return bindSiteRow(pos, convertView, parent);
        }

        @Override
        public View getDropDownView(int pos, View convertView, ViewGroup parent) {
            return bindSiteRow(pos, convertView, parent);
        }

        private View bindSiteRow(int pos, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MainActivity.this)
                        .inflate(R.layout.item_site, parent, false);
            }
            String name = getItem(pos);
            ((TextView) convertView.findViewById(R.id.tv_nama_site)).setText(name);
            bindLogo(MainActivity.this,
                    (ImageView) convertView.findViewById(R.id.iv_logo),
                    (TextView) convertView.findViewById(R.id.tv_huruf), name);
            return convertView;
        }
    }
}
