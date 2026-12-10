package com.rf7.simplemulti;

/** Slot akun ke-32 (proses :acct32, cookie WebView terpisah). */
public class Slot32Activity extends AccountActivity {
    @Override
    protected int slotIndex() {
        return 31;
    }
}
