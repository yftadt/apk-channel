package com.sign.command;

import com.sign.listener.SignApkable;
import com.sign.manager.SignInUI;

//apk签名
public class SignDataControls implements SignApkable {
    private SignInUI signIn;

    public void setSignIn(SignInUI signIn) {
        this.signIn = signIn;
    }

    @Override
    public void onSignApk(String... value) {
        //apksigner地址,待签名apk，签名apk存放地址，签名文件，签名别名，签名密码
        //app
        String[] apks = new String[2];
        apks[0] = value[1];//未签名的apk
        apks[1] = value[2];//签名之后的apk
        //
        String[] keys = new String[4];
        keys[0] = value[3];//签名文件
        keys[1] = value[5];//密码
        keys[2] = value[4];//别名
        keys[3] = value[5];//别名密码
        boolean isSuccess = ApkManager.apkSign(value[0], keys, apks);
        if (isSuccess) {
            signIn.setMsg("签名完成");
        } else {
            signIn.setMsg(ApkManager.cmdMsg);
        }
    }

    @Override
    public void onRedSignFile(String... value) {
        //签名文件， 签名密码
        String[] keys = new String[2];
        keys[0] = value[0];//签名文件
        keys[1] = value[1];//密码
        String path = "D:\\android_pros\\java\\apk-channel\\out\\artifacts\\apk_channel_jar\\jre1.8.0_291_32bit\\bin\\keytool.exe";
        ApkManager.apkSignFileMsg(keys);
        //String msg = ApkManager.cmdMsg.replace("\n", "<br>");
        //signIn.setMsg("<HTML>" + msg + "</HTML>");
        //String md5 = MD5Utils.getApkSignMD5("D6:D4:14:EE:72:F6:6D:C1:D1:8E:AC:91:C7:33:91:A7:D6:26:FB:96");
        //System.out.println("md5=" + md5);
        String cmdMsg = ApkManager.cmdMsg;
        //格式化
        /*cmdMsg = cmdMsg.replace("MD5: ", "MD5: \n");
        cmdMsg = cmdMsg.replace("SHA1: ", "SHA1: \n");
        cmdMsg = cmdMsg.replace("SHA256: ", "SHA256: \n");*/
        signIn.setMsg(cmdMsg);
    }

}
