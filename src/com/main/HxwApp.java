package com.main;

import com.file.DateUtile;
import com.sign.command.ApkManager2;
import com.sign.command.SignDataControls;
import com.sign.manager.SignInUI;
import com.signing.CertificateInfo;
import com.signing.KeystoreHelper;
import com.signing.KeytoolException;
import com.signing.SigningReportTask;

import java.io.File;
import java.io.FileNotFoundException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.util.Date;
import java.util.Locale;

//好想玩APP
public class HxwApp {
    //app重新签名
    public static void main(String[] args) {
        //test2();
        //test21();
        //test();
        //test3();
         //test9();
        //test8();
        showUI();
    }

    public static void showUI() {
        SignInUI signIn = new SignInUI(new SignDataControls());
        signIn.showView();
    }

    public static void test() {
        //删除
        //java -jar apktool.jar empty-framework-dir
        ApkManager2.getInstance().onApkUnPriority(null);
    }


//apktool:cd D:\android_pros\java\apk-channel\out\artifacts\apk_channel_jar\lib
//反编译之前先运行：java -jar apktool.jar empty-framework-dir
    //apktool d D:\test\tysh.apk -o D:\test\tysh_4 --resources
    public static void test2() {
        //反编译
        //apktool  d D:\有问题的包\base_123.apk -o D:\有问题的包\base_123_2
        //ApkManager2.getInstance().onApkUnzZip("D:\\有问题的包\\base_123.apk", "D:\\有问题的包\\base_123_2");
        ApkManager2.getInstance().onApkUnzZip("D:\\test\\tysh.apk", "D:\\test\\tysh_2");

    }
    public static void test21() {
        //打包 目录不能含有中文
        //apktool b D:\有问题的包\base_123_2 -o D:\有问题的包\base_123_nosign.apk
        //ApkManager2.getInstance().onFileToApk("D:\\有问题的包\\base_123_nosign.apk", "D:\\有问题的包\\base_123");
        ApkManager2.getInstance().onFileToApk("D:\\test\\tysh_nosign_2.apk", "D:\\test\\tysh_2");

    }
    public static void test3() {
        //获取签名信息
        ApkManager2.getInstance().onRedSignFile2("D:\\test\\lioncourage.jks", "258369", "lioncourage", "258369");


    }
//apksigner:cd D:\Android\Sdk\build-tools\30.0.2\apksigner.bat
    public static void test31() {
        //获取签名信息
        ApkManager2.getInstance().onRedSignFile2("D:\\apk\\test1\\osdhcyfbc.jks", "258369", "osdhcyfbc", "258369");


    }

    public static void test4() {
        //获取签名信息
        ApkManager2.getInstance().onRedSignFile3("D:\\test\\lioncourage.jks", "258369", "lioncourage", "258369");
    }

    public static void test8() {
        //验证下签名是否有效
        ApkManager2.getInstance().onRedSignFileOk("D:\\test\\lioncourage.jks");
    }

    public static void test9() {
        //boolean v1SigningEnabled
        //Whether signing using JAR Signature Scheme (aka v1 signing) is enabled.
        //
        //boolean v2SigningEnabled
        //Whether signing using APK Signature Scheme v2 (aka v2 signing) is enabled.
        String[] values = new String[]{"D:\\apk\\test1\\osdhcyfbc.jks", "258369", "osdhcyfbc", "258369"};
        String[] values2 = new String[]{"D:\\test\\lioncourage.jks", "258369", "lioncourage", "258369"};
        String[] values3 = new String[]{"D:\\test\\calligraphyelegance.jks", "258369", "calligraphyelegance", "258369"};
        //代码 获取签名信息
        new SigningReportTask().signRed(values2);
    }
//keytool -genkey -v -keystore my-release-key.keystore -alias my-key-alias -keyalg RSA -keysize 2048 -validity 10000


}
