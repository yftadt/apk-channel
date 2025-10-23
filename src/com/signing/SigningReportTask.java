package com.signing;

import com.file.DateUtile;

import java.io.File;
import java.io.FileNotFoundException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.util.Date;
import java.util.Locale;

/**
 * 读取签名文件
 */
public class SigningReportTask {
    // 密钥库类型
    private String PP_KEYSTORE_TYPE = "AndroidKeyStore";
    // 密钥库别名
    private String PP_KEYSTORE_ALIAS = "pp_keystore_alias";
    // 加密算法标准算法名称
    private String PP_TRANSFORMATION = "RSA/ECB/PKCS1Padding";
    private String jks = "jks";
    private String PKCS12 = "PKCS12";

    //String[] values = new String[]{"D:\\apk\\test1\\osdhcyfbc.jks", "258369", "osdhcyfbc", "258369"};
    //签名文件，签名文件密码，别名，别名密码
    public void signRed(String... values) {
        //代码 获取签名信息
        try {

            CertificateInfo certificateInfo =
                    KeystoreHelper.getCertificateInfo(
                            PKCS12,
                            new File(values[0]),//签名文件
                            values[1],//签名文件密码
                            values[3],//别名密码
                            values[2]);//别名
            String md5 = getFingerprint(certificateInfo.getCertificate(), "MD5");
            System.out.println("md5=" + md5);
            String sha1 = getFingerprint(certificateInfo.getCertificate(), "SHA1");
            System.out.println("sha1=" + sha1);
            String sha256 =
                    getFingerprint(certificateInfo.getCertificate(), "SHA-256");
            System.out.println("SHA-256=" + sha256);
            Date notAfter = certificateInfo.getCertificate().getNotAfter();
            System.out.println("有效期至：" + DateUtile.getTimeYMDHMS(notAfter));
        } catch (KeytoolException e) {
            throw new RuntimeException(e);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private String getFingerprint(Certificate cert, String hashAlgorithm) {
        if (cert == null) {
            return null;
        }
        try {
            MessageDigest digest = MessageDigest.getInstance(hashAlgorithm);
            return toHexadecimalString(digest.digest(cert.getEncoded()));
        } catch (NoSuchAlgorithmException | CertificateEncodingException e) {
            // ignore
        }
        return null;
    }

    private String toHexadecimalString(byte[] value) {
        StringBuilder sb = new StringBuilder();
        int len = value.length;
        for (int i = 0; i < len; i++) {
            int num = ((int) value[i]) & 0xff;
            if (num < 0x10) {
                sb.append('0');
            }
            sb.append(Integer.toHexString(num));
            if (i < len - 1) {
                sb.append(':');
            }
        }
        return sb.toString().toUpperCase(Locale.US);
    }
}
