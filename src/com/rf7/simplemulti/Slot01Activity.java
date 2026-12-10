package com.rf7.simplemulti;

/** Slot akun ke-1 (proses :acct01, cookie WebView terpisah). */
public class Slot01Activity extends AccountActivity {
    @Override
    protected int slotIndex() {
        return 0;
    }
}
