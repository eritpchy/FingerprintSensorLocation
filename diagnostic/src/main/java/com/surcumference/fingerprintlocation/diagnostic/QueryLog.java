package com.surcumference.fingerprintlocation.diagnostic;

import android.util.Log;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;
import org.json.JSONObject;

final class QueryLog {
    static void emit(JSONObject query) {
        try {
            String json = query.toString();
            byte[] raw = json.getBytes(StandardCharsets.UTF_8);
            String payload = QrExport.payload(json).substring("FPSL1:".length());
            String id = UUID.randomUUID().toString();
            StringBuilder digest = new StringBuilder();
            for (byte b : MessageDigest.getInstance("SHA-256").digest(raw))
                digest.append(String.format(java.util.Locale.ROOT,"%02x",b & 255));
            int count = (payload.length() + 1599) / 1600;
            Log.i("FingerprintLocation", "FINGERPRINT_QUERY_META=" + new JSONObject()
                    .put("schema",1).put("exportId",id).put("bytes",raw.length)
                    .put("sha256",digest.toString()).put("parts",count)
                    .put("captureElapsedRealtimeMs",query.getLong("captureElapsedRealtimeMs")));
            for (int i = 0; i < count; i++)
                Log.i("FingerprintLocation", "FINGERPRINT_QUERY_PART=" + new JSONObject()
                        .put("exportId",id).put("part",i + 1).put("parts",count)
                        .put("payload",payload.substring(i * 1600,Math.min(payload.length(),(i + 1) * 1600))));
        } catch (Exception error) {
            Log.w("FingerprintLocation", "FINGERPRINT_QUERY_EXPORT_FAILED=" + error.getClass().getSimpleName());
        }
    }
    private QueryLog() {}
}
