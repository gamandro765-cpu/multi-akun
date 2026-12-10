package com.rf7.simplemulti;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Penyimpanan akun sederhana di SharedPreferences (satu JSON per slot). */
public final class AccountStore {
    private static final String PREFS = "multi_simpel_akun";
    private static final String KEY_PREFIX = "acc_";

    public static class Account {
        public int slot;
        public String name;
        public String site;
        public String url;

        public Account(int slot, String name, String site, String url) {
            this.slot = slot;
            this.name = name;
            this.site = site;
            this.url = url;
        }
    }

    public static List<Account> loadAll(Context ctx) {
        List<Account> out = new ArrayList<Account>();
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (int i = 0; i < Sites.MAX_ACCOUNTS; i++) {
            String raw = sp.getString(KEY_PREFIX + i, null);
            if (raw == null) continue;
            try {
                JSONObject o = new JSONObject(raw);
                out.add(new Account(i, o.optString("name"), o.optString("site"),
                        o.optString("url")));
            } catch (Exception ignored) {
                // entri rusak dilewati
            }
        }
        return out;
    }

    public static Account load(Context ctx, int slot) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String raw = sp.getString(KEY_PREFIX + slot, null);
        if (raw == null) return null;
        try {
            JSONObject o = new JSONObject(raw);
            return new Account(slot, o.optString("name"), o.optString("site"),
                    o.optString("url"));
        } catch (Exception ignored) {
            return null;
        }
    }

    public static void save(Context ctx, Account a) {
        try {
            JSONObject o = new JSONObject();
            o.put("name", a.name);
            o.put("site", a.site);
            o.put("url", a.url);
            ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                    .edit().putString(KEY_PREFIX + a.slot, o.toString()).apply();
        } catch (Exception ignored) {
        }
    }

    public static void delete(Context ctx, int slot) {
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().remove(KEY_PREFIX + slot).apply();
    }

    /** Slot kosong pertama, atau -1 kalau sudah penuh (50 akun). */
    public static int firstFreeSlot(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        for (int i = 0; i < Sites.MAX_ACCOUNTS; i++) {
            if (!sp.contains(KEY_PREFIX + i)) return i;
        }
        return -1;
    }
}
