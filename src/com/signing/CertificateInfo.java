package com.signing;

import java.security.PrivateKey;
import java.security.cert.X509Certificate;


/**
 * Signing information.
 *
 * Both the {@link PrivateKey} and the {@link X509Certificate} are guaranteed to be non-null.
 *
 */
public class CertificateInfo {
    public final PrivateKey mKey;
    public final X509Certificate mCertificate;

    public CertificateInfo(  PrivateKey key,  X509Certificate certificate) {
        mKey =key;
        mCertificate = certificate;
    }

    public PrivateKey getKey() {
        return mKey;
    }

    public X509Certificate getCertificate() {
        return mCertificate;
    }
}
