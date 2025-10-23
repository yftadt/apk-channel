package com.sign.bean;

import java.io.Serializable;

//要保存的签名对象
public class SignInBean implements Serializable {
    //apksigner地址
    public String signerPath;
    //待签名apk
    public String noSignApkInputPath;
    //签名apk存放地址
    public String signApkInputPath;
    //签名文件
    public String signFileInputPath;
    //签名别名
    public String signNameInputPath;
    //签名密码
    public String signPwdInputPath;

}
