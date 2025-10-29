package com.main;

import com.configure.SYConfig;
import com.sign.change.ApkChangeFile;
import com.sign.command.ApkManager;
import org.dom4j.DocumentException;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;

/**
 * NBC  App处理
 */
public class NBCApp {
    public static void main(String[] args) {
        nbcApp();
    }

    private static void nbcApp() {
        String dir = "D:\\apk\\test3\\nbc1160\\nuApk";
        String apkPath = "D:\\apk\\test3\\nbc1160\\nbc1160.apk";
        //解压apk  渠道数据在这里 D:\\apk\\test3\\nbc1160\\nuApk\\smali_classes8\\com\\app\\ui\\activity
        unApk(apkPath,dir);
        //apk解压目录
        // String unApkPath = dir;
        // signData(unApkPath,150,false);
    }

    //解压apk
    private static void unApk(String apkPath,String unApkPath) {
        System.out.println("app==>" + apkPath);
        System.out.println("app==>" + unApkPath);
        ApkManager.apkUnzZip(apkPath, unApkPath);
    }

    /**
     * @param unApkPath 解压目录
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
