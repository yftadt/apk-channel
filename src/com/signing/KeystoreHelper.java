package com.signing;

import com.sun.deploy.uitoolkit.impl.fx.ui.CertificateDialog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.security.KeyStore;
import java.security.cert.X509Certificate;

public class KeystoreHelper {
    /**
     * Returns the CertificateInfo for the given signing configuration.
     *
     * @param storeType     an optional type of keystore; if {@code null} the default
     * @param storeFile     the file where the store should be created
     * @param storePassword a password for the key store
     * @param keyPassword   a password for the key
     * @param keyAlias      the alias under which the key is stored in the store
     * @return the certificate info if it could be loaded
     * @throws KeytoolException      If the password is wrong
     * @throws FileNotFoundException If the store file cannot be found
     */

    public static CertificateInfo getCertificateInfo(
            String storeType,
            File storeFile,
            String storePassword,
            String keyPassword,
            String keyAlias)
            throws KeytoolException, FileNotFoundException {
        try {
            KeyStore keyStore = KeyStore.getInstance(
                    storeType != null ? storeType : KeyStore.getDefaultType());

            FileInputStream fis = new FileInputStream(storeFile);
            keyStore.load(fis, storePassword.toCharArray());
            fis.close();

            char[] keyPasswordArray = keyPassword.toCharArray();
            KeyStore.PrivateKeyEntry entry =
                    (KeyStore.PrivateKeyEntry)
                            keyStore.getEntry(
                                    keyAlias, new KeyStore.PasswordProtection(keyPasswordArray));

            if (entry == null) {
                throw new KeytoolException(
                        String.format(
                                "No key with alias '%1$s' found in keystore %2$s",
                                keyAlias,
                                storeFile.getAbsolutePath()));
            }

            return new CertificateInfo(
                    entry.getPrivateKey(),
                    (X509Certificate) entry.getCertificate());
        } catch (FileNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new KeytoolException(
                    String.format("Failed to read key %1$s from store \"%2$s\": %3$s",
                            keyAlias, storeFile, e.getMessage()),
                    e);
        }
    }
}
