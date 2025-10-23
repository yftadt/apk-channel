package com.sign.listener;

/**
 * 签名接口
 */
public interface SignApkable {
    //签名
    void onSignApk(String... value);
    //读取签名文件信息
    void onRedSignFile(String... value);
}
