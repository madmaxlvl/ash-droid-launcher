package io.github.afsenovilla.ashdroid.launcher;

import android.content.Context;
import android.system.Os;
import android.util.Base64;
import android.util.Log;
import java.io.*;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.util.Enumeration;

/** OpenSSL consumes a PEM bundle; use the device's enabled system trust roots. */
public final class FusionTls {
    private FusionTls() {}
    public static void prepare(Context context) {
        StartupReport.mark(context, "HTTPS trust begin");
        File target = new File(context.getFilesDir(), "pfd-system-ca.pem");
        File tmp = new File(context.getFilesDir(), "pfd-system-ca.tmp");
        try {
            KeyStore store = KeyStore.getInstance("AndroidCAStore");
            store.load(null);
            int count=0;
            try (FileOutputStream out = new FileOutputStream(tmp)) {
                Enumeration<String> aliases=store.aliases();
                while(aliases.hasMoreElements()) {
                    String alias=aliases.nextElement();
                    if(!alias.startsWith("system:"))continue;
                    Certificate cert=store.getCertificate(alias);
                    if(cert==null)continue;
                    String pem="-----BEGIN CERTIFICATE-----\n"+Base64.encodeToString(cert.getEncoded(), Base64.NO_WRAP)+"\n-----END CERTIFICATE-----\n";
                    out.write(pem.getBytes(java.nio.charset.StandardCharsets.US_ASCII));
                    count++;
                }
                if(count==0)throw new IOException("No Android system CA certificates");
                out.getFD().sync();
            }
            Os.rename(tmp.getAbsolutePath(),target.getAbsolutePath());
            Os.setenv("SSL_CERT_FILE",target.getAbsolutePath(),true);
            Os.setenv("PFD_CA_BUNDLE",target.getAbsolutePath(),true);
            StartupReport.mark(context, "HTTPS trust ready ("+count+" system roots)");
            Log.i("PokeFusionDS","Loaded "+count+" system CA certificates for native HTTPS");
        } catch(Exception e) {
            tmp.delete();
            StartupReport.mark(context, "HTTPS trust unavailable");
            // Fail closed: do not turn off verification, even if the CA store is unavailable.
            Log.e("PokeFusionDS","Could not prepare Android HTTPS trust bundle",e);
        }
    }
}
