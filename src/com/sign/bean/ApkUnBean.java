package com.sign.bean;

import java.io.Serializable;

//要保存的反编译对象
public class ApkUnBean implements Serializable {
    //apk地址
    public String apkPath;
    //apk反编译文件夹
    public String unApkFilePath;
    //待打包成apk的文件夹
    public String fileToApkFilePath;
    //待签名apk
    public String noSignApkPath;
}
