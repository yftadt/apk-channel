package com.main;

import com.configure.SYConfig;
import com.sign.change.ApkChangeFile;
import com.sign.command.ApkManager;
import org.dom4j.DocumentException;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

/**
 * Created by Administrator on 2021/2/3 0003.
 */
public class SYApp {
    public static void main(String[] args) {
        //apk解压目录
        String unApkPath = SYConfig.getSavePath() + "\\unApk";
        //unApk(unApkPath);
        //sign100(unApkPath);
        //100-130
        // signMore(unApkPath,100,130,false);
        //149-250
        //signMore(unApkPath, 149, 249, false);
        signData(unApkPath,150,false);
    }

    //0-100
    private static void sign100(String unApkPath) {
        for (int i = 0; i < 100; i++) {
            int index = i + 1;
            signData(unApkPath, index, true);
        }
    }

    /**
     * @param unApkPath 解压目录
     * @param start     开始索引
     * @param end       结束索引
     * @param isAutoReg true 自动注册 false 显示注册按钮
     */
    private static void signMore(String unApkPath, int start, int end, boolean isAutoReg) {
        for (int i = start; i < end; i++) {
            int index = i + 1;
            signData(unApkPath, index, isAutoReg);
        }
    }

    /**
     * @param unApkPath 解压目录
     * @param index     渠道号桥接
     * @param isAutoReg true 自动注册 false 显示注册按钮
     */
    private static void signData(String unApkPath, int index, boolean isAutoReg) {
        String channelName = "shunli" + index;
        HashMap<String, String> map = new HashMap();
        //修改渠道名称
        map.put("APP_CHANNEL_NAME", channelName);
        //自动注册
        int autoReg = 1;
        if (isAutoReg) {
            autoReg = 1;
        } else {
            //有注册按钮
            autoReg = 2;
        }
        map.put("APP_AUTO_REG", autoReg + "");
        signSpk(unApkPath, map, channelName);

    }

    private static void signSpk(String unApkPath, HashMap<String, String> map, String channelName) {

        try {
            ApkChangeFile.changeManifest(unApkPath, map);
        } catch (IOException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        }
        //新的app（未签名）
        String notSignApk = SYConfig.getSavePath() + "\\notSign\\" + "siyu_2.0.9_" + channelName + ".apk";
        //新的app（已签名）
        String signApk = SYConfig.getSavePath() + "\\sign\\" + "siyu_2.0.9_" + channelName + ".apk";//签名之后的apk
        newApk(unApkPath, notSignApk, signApk);
    }

    //解压apk
    private static void unApk(String unApkPath) {
        //项目跟目录 F:\java_code\ApkChannel
        String path = new File("").getAbsolutePath();
        //apk目录
        String apkPath = path + "\\" + "siyu_2.0.9.apk";
        System.out.println("app==>" + apkPath);

        System.out.println("app==>" + unApkPath);
        ApkManager.apkUnzZip(apkPath, unApkPath);
    }

    //文件夹没有就要创建
    private static void fileCreate(String path) {
        File file = new File(path);
        file = new File(file.getParent());
        if (!file.exists()) {
            file.mkdirs();
        }
    }

    //打包和签名apk
    private static void newApk(String unApkPath, String notSignApk, String signApk) {
        fileCreate(notSignApk);
        fileCreate(signApk);
        //打包
        ApkManager.fileToApk(notSignApk, unApkPath);
        //设置apk
        String[] apks = new String[2];
        apks[0] = notSignApk;//未签名的apk
        apks[1] = signApk;//签名之后的apk
        //签名
        ApkManager.apkSign(SYConfig.getJarsigner(), SYConfig.getKeys(), apks);
    }

}
