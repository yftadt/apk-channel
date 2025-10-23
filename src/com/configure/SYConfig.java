package com.configure;

import java.io.File;

/**
 * 配置
 * Created by Administrator on 2021/2/3 0003.
 */
public class SYConfig {
    private static String savePath;

    //保存文件的根目录
    public static String getSavePath() {
        if (savePath == null) {
            String path = new File("").getAbsolutePath();
            String parentPath = new File(path).getParent();
            parentPath += "\\apps";
            File file = new File(parentPath);
            if (!file.exists()) {
                file.mkdirs();
            }
            savePath = parentPath;
        }
        return savePath;
    }

    //获取签名文件
    public static String[] getKeys() {
        String[] keys = new String[4];
        keys[0] = getKeystor();//签名文件
        keys[1] = "lbspyss546400...";//密码
        keys[2] = "lbsp.keydhjashj";//别名
        keys[3] = "lbspyss585821...";//别名密码
        return keys;
    }

    //签名文件
    private static String getKeystor() {
        String path = new File("").getAbsolutePath();
        String keystor = path + "\\" + "lbsp.keykjsh";
        return keystor;
    }

    //打包和签名命令文件
    public static String getJarsigner() {
        String jarsigner = "E:\\android_studio_installer\\sdk\\build-tools\\29.0.3\\apksigner";
        jarsigner="F:\\Android\\android-sdk\\build-tools\\28.0.3\\apksigner";
        jarsigner="D:\\Android\\Sdk\\build-tools\\30.0.2\\apksigner.bat";
        return jarsigner;
    }
}
