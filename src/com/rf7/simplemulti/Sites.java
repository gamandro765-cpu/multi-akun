package com.rf7.simplemulti;

import android.content.Context;

/** Daftar situs yang bisa dipilih tiap akun. URL custom ditangani terpisah. */
public final class Sites {
    public static final int MAX_ACCOUNTS = 50;

    // {nama tampil, url, kunci logo (drawable logo_<kunci>, "" = tanpa logo)}.
    public static final String[][] SITES = {
            {"Muse", "https://muse.ai", "muse"},
            {"TikTok", "https://www.tiktok.com", "tiktok"},
            {"Facebook", "https://www.facebook.com", "facebook"},
            {"Instagram", "https://www.instagram.com", "instagram"},
            {"X", "https://x.com", "x"},
            {"YouTube", "https://www.youtube.com", "youtube"},
            {"Threads", "https://www.threads.net", "threads"},
            {"Dola", "https://dola.ai", "dola"},
            {"Canva", "https://www.canva.com", "canva"},
            {"LinkedIn", "https://www.linkedin.com", "linkedin"},
            {"Pinterest", "https://www.pinterest.com", "pinterest"},
            {"Reddit", "https://www.reddit.com", "reddit"},
            {"Telegram Web", "https://web.telegram.org", "telegram"},
            {"WhatsApp Web", "https://web.whatsapp.com", "whatsapp"},
            {"Discord", "https://discord.com", "discord"},
            {"CapCut", "https://www.capcut.com", "capcut"},
            {"lynk.id", "https://lynk.id", "lynk"},
            {"Zoyalink", "https://zoyalink.com", "zoyalink"},
            {"URL Custom", "", ""},
    };

    /** Warna fallback (kotak huruf) kalau logo situs tidak ada. */
    public static final int[] FALLBACK_COLORS = {
            0xFF2E5AAC, 0xFF0E7C6B, 0xFFE07B39,
            0xFF7C4DA0, 0xFF2E7D32, 0xFFC62828, 0xFF5D4037,
    };

    public static String[] names() {
        String[] out = new String[SITES.length];
        for (int i = 0; i < SITES.length; i++) out[i] = SITES[i][0];
        return out;
    }

    /** Index entri "URL Custom" di daftar. */
    public static int customIndex() {
        return SITES.length - 1;
    }

    /** Kunci logo untuk nama situs, atau "" kalau tidak ada. */
    public static String logoKeyForSite(String siteName) {
        if (siteName == null) return "";
        for (int i = 0; i < SITES.length; i++) {
            if (SITES[i][0].equals(siteName)) return SITES[i][2];
        }
        return "";
    }

    /** Resource id drawable logo situs, atau 0 kalau tidak ada. */
    public static int logoResId(Context ctx, String siteName) {
        String key = logoKeyForSite(siteName);
        if (key.isEmpty()) return 0;
        return ctx.getResources().getIdentifier("logo_" + key, "drawable",
                ctx.getPackageName());
    }

    /** Warna kotak fallback berdasarkan nama situs. */
    public static int fallbackColor(String siteName) {
        if (siteName == null) siteName = "?";
        int idx = Math.abs(siteName.hashCode()) % FALLBACK_COLORS.length;
        return FALLBACK_COLORS[idx];
    }
}
