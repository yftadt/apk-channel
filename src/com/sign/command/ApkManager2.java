package com.sign.command;

import com.cmd.CmdBase;
import com.file.EXE4J;
import com.sign.listener.CmdLinkable;
import com.sign.listener.CmdMsgable;
import com.sign.manager.SignInUI;

import java.io.File;
import java.io.FileInputStream;
import java.security.KeyStore;
import java.util.ArrayList;

/**
 * 操作控制
 */
public class ApkManager2 extends CmdBase {
    private static ApkManager2 devManager;

    public static ApkManager2 getInstance() {
        if (devManager == null) {
            devManager = new ApkManager2();
        }
        return devManager;
    }

    //cmd命令输出和状态 传递出去
    private CmdMsgable cmdMsgable;

    public ApkManager2 setCmdMsgListener(CmdMsgable cmdMsgable) {
        this.cmdMsgable = cmdMsgable;
        return this;
    }

    /**
     * 要使用  apktool.jar ，它在 lib里
     * 反编译之前先调用,要删除1.apk
     * java -jar apktool.jar empty-framework-dir
     */
    public void onApkUnPriority(CmdLinkable cmdLinkable) {
        String cmd = "cmd.exe /c java -jar apktool.jar empty-framework-dir ";
        File file = new File(filePath);
        onRun(cmd, file, cmdLinkable);
    }

    /**
     * 反编译APK
     * 要使用 apktool.bat （其中 它只向了同目录下的 apktool.jar），它在 lib里
     *
     * @param apkPath   apk路径
     * @param unApkFile 反编译文件夹
     * @return
     */
    public void onApkUnzZip(String apkPath, String unApkFile) {
        onApkUnPriority(new CmdLinkable() {
            @Override
            public void onCmdState(int state, String res) {
                if (state != CmdBase.CMD_RUN_COMPLETE) {
                    return;
                }
                // 1 解压 2.0以下
                // String cmd = "cmd.exe /c apktool d  -f " + apkPath + " " + unApkFile;
                //1 解压 2.0
                String cmd2 = "cmd.exe /c apktool d [-s] -f " + apkPath + " -o " + unApkFile;
                cmd2 = "cmd.exe /c apktool  d " + apkPath + " -o " + unApkFile;
                onRun(cmd2);
            }
        });
    }

    /**
     * 打包
     * 要使用 apktool.bat （其中 它只向了同目录下的 apktool.jar），它在 lib里
     *
     * @param apkPath          apk名称（全名称 包括路径）
     * @param apkDirectoryPath 反编译后项目目录
     * @return
     */
    public void onFileToApk(String apkPath, String apkDirectoryPath) {
        onApkUnPriority(new CmdLinkable() {
            @Override
            public void onCmdState(int state, String res) {
                if (state != CmdBase.CMD_RUN_COMPLETE) {
                    return;
                }
                onFileToApkCmd(apkPath, apkDirectoryPath);
            }
        });

    }

    /**
     * 要使用 apktool.bat （其中 它只向了同目录下的 apktool.jar），它在 lib里
     *
     * @param apkPath          apk名称（全名称 包括路径）
     * @param apkDirectoryPath 反编译后项目目录
     */
    private void onFileToApkCmd(String apkPath, String apkDirectoryPath) {
        //String cmd = "cmd.exe /c apktool b " + unApkFile + " -o " + apkPath;
        //apktool b 反编译后项目目录 -o 新apk名称.apk
        String cmd = "cmd.exe /c apktool b " + apkDirectoryPath + " -o " + apkPath + " ";
        onRun(cmd, new CmdLinkable() {

            @Override
            public void onCmdState(int state, String res) {
                //I: Built apk into: D:\apk\test1\no_sign11_3.apk 碰到此输出 可以结束命令
                if (res != null && res.contains("Built apk into:")) {
                    //结束命令
                    onCmdEnd();
                }
            }
        });

    }

    /**
     * 要使用 java 1.8 的jre 下的 keytool 运行  可得到 md5 信息，其它的jdk版本貌似不行
     * 获取签名信息
     */
    public void onRedSignFile(String... value) {
        //签名文件， 签名密码
        String[] keys = new String[2];
        keys[0] = value[0];//签名文件
        keys[1] = value[1];//密码
        if (EXE4J.isExe4j()) {
            File file = null;
            String pre = "";
            if (EXE4J.isCmdFile()) {
                file = EXE4J.getCmdFile();
                pre = "cmd.exe /c ";
            }
            //使用exe4j 把Jar 转 可执行程序时用 gbk
            String codeType = "-J-Dfile.encoding=gbk";
            String command = pre + "keytool " + codeType + " -list -v -keystore " + keys[0] + " -storepass " + keys[1];
            //cmdMsg = print(command, file);
            // System.out.println("apkSignMsg=" + cmdMsg);
            onRun(command, file);
        } else {
            //编译器运行时 使用 UTF-8
            String codeType = "-J-Dfile.encoding=UTF-8";
            //keytool -list -v -keystore test.keystore
            String command = "keytool " + codeType + " -list -v -keystore " + keys[0] + " -storepass " + keys[1];
            //cmdMsg = print(command, null);
            //System.out.println("apkSignMsg=" + cmdMsg);
            onRun(command, null, null);
        }
    }

    public void onRedSignFile2(String... value) {
        //签名文件， 签名密码
        String filePath = value[0];//签名文件
        String filePWD = value[1];//签名密码
        String aliasName = value[2];//别名
        String aliasPWD = value[3];//别名密码
        boolean isExe4j = EXE4J.isExe4j();
        if (isExe4j) {
            File file = null;
            String pre = "";
            if (EXE4J.isCmdFile()) {
                file = EXE4J.getCmdFile();
                pre = "cmd.exe /c ";
            }
            //使用exe4j 把Jar 转 可执行程序时用 gbk
            String codeType = "-J-Dfile.encoding=gbk";
            //keytool -J-Dfile.encoding=UTF-8 -list -v -keystore D:\test\lioncourage.jks  -alias lioncourage -storepass 258369 -keypass 258369
            //-keypass:别名密码 -storepass：密匙库密码
            String command = pre + "keytool " + codeType + " -list -v -keystore " + filePath + " -alias " + aliasName + " -storepass " + filePWD + " -keypass " + aliasPWD;
            //cmdMsg = print(command, file);
            // System.out.println("apkSignMsg=" + cmdMsg);
            onRun(command, file);
        } else {
            //编译器运行时 使用 UTF-8
            String codeType = "-J-Dfile.encoding=UTF-8";
            //keytool -list -v -keystore test.keystore
            String command = "keytool " + codeType + " -list -v -keystore " + filePath + " -alias " + aliasName + " -storepass " + filePWD + " -keypass " + aliasPWD;
            //cmdMsg = print(command, null);
            //System.out.println("apkSignMsg=" + cmdMsg);
            onRun(command, null, null);
        }
    }
    public void onRedSignFile3(String... value) {
        //签名文件， 签名密码
        String filePath = value[0];//签名文件
        String filePWD = value[1];//签名密码
        String aliasName = value[2];//别名
        String aliasPWD = value[3];//别名密码
        System.out.println("签名文件:"+filePath);
        System.out.println("签名文件密码:"+filePWD);
        try {
            // 指定KeyStore文件路径
            String keyStorePath = filePath;
            char[] keyStorePassword = filePWD.toCharArray(); // KeyStore密码
            // 指定KeyStore类型，例如JKS或PKCS12
            String keyStoreType = KeyStore.getDefaultType(); // 默认为JKS，也可以显式指定为"PKCS12"
            keyStoreType="PKCS12";
            // 加载KeyStore
            KeyStore keyStore = KeyStore.getInstance(keyStoreType);
            FileInputStream fis = new FileInputStream(keyStorePath);
            keyStore.load(fis, keyStorePassword);
            fis.close();
            // 接下来，你可以使用keyStore对象获取证书信息
            // 获取特定的密钥条目（包含证书）
            String alias = aliasName; // 密钥条目的别名
            char[] aliasPassword = aliasPWD.toCharArray(); // KeyStore密码
            KeyStore.ProtectionParameter protParam = new KeyStore.PasswordProtection(aliasPassword); // 密码保护参数
            KeyStore.Entry entry = keyStore.getEntry(alias, protParam);
            if (entry instanceof KeyStore.PrivateKeyEntry) {
                KeyStore.PrivateKeyEntry privateKeyEntry = (KeyStore.PrivateKeyEntry) entry;
                java.security.cert.Certificate[] chain = privateKeyEntry.getCertificateChain(); // 获取证书链
                System.out.println("Certificate Chain:");
                for (java.security.cert.Certificate cert : chain) {
                    System.out.println("Subject: " + ((java.security.cert.X509Certificate) cert).getSubjectX500Principal()); // 打印证书主题
                    System.out.println("Issuer: " + ((java.security.cert.X509Certificate) cert).getIssuerX500Principal()); // 打印证书颁发者
                }
            } else {
                System.out.println("Entry is not a PrivateKeyEntry");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //验证下签名文件 是否有效
    public void onRedSignFileOk(String value) {
        String command = "keytool -list -v -keystore " + value;
        //cmdMsg = print(command, null);
        //System.out.println("apkSignMsg=" + cmdMsg);
        onRun(command, null, null);
    }


    /**
     * 要使用 Android\Sdk\build-tools\30.0.2 下的  apksigner.bat 进行命令签名
     * apk 签名
     * 当密码与别名密码一致时，不会要二次输入
     *
     * @param value 签名文件信息
     */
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
        //
        String cmd = getApkSignCmd(value[0], keys, apks);
        ArrayList<String> dataKeys = new ArrayList();
        //Keystore password for signer (签名密码)
        dataKeys.add("Keystore password for signer");
        //"yueyunclient" password for signer (别名密码)
        dataKeys.add("\"" + keys[2] + "\"" + " password for signer");
        //
        ArrayList<String> dataValues = new ArrayList();
        //签名密码
        dataValues.add(keys[1]);
        //别名密码
        dataValues.add(keys[3]);
        //
       /* for (int i = 0; i < dataKeys.size(); i++) {
            System.out.println("key===>" + dataKeys.get(i));
            System.out.println("value===>" + dataValues.get(i));
        }*/
        File file = new File(filePath);
        onRunCmd2(cmd, file, dataKeys, dataValues, new OnCmdBack() {
            @Override
            public void onCmdResult(int state, String res) {
                if (cmdMsgable != null) {
                    cmdMsgable.onCmdMsgable(state, res);
                }
            }
        });
    }

    /**
     * @param jarsigner jarsigner命令目录
     * @param keys      签名文件相关[签名文件，签名密码，别名，别名密码]
     * @param apks      apk[未签名的apk,新的apk]
     * @return 组装好的签名命令，当密码与别名密码一致时，不会要二次输入
     */
    private String getApkSignCmd(String jarsigner, String[] keys, String[] apks) {
        // apksigner sign --ks (签名地址) --ks-key-alias (别名) --out (签名后的apk地址) (待签名apk地址)
        String cmd2 = "cmd.exe /c " + jarsigner
                + "  sign --ks " + keys[0]
                + "  --ks-key-alias " + keys[2]
                + " --out " + apks[1] + " " + apks[0];
        return cmd2;
    }
    //apksigner sign --ks D:\test\osdhcyfbc.jks --ks-key-alias osdhcyfbc --out D:\test\tysh_sign_3.apk D:\test\tysh_nosign_3.apk
    private String cmdSign="apksigner -verbose " +
            " -keystore D:\\test\\osdhcyfbc.jks" +
            " -storepass 258369" +
            " -signedjar D:\\test\\tysh_sign_3.apk" +
            " -digestalg SHA1 -sigalg MD5withRSA D:\\test\\tysh_nosign_3.apk" +
            " osdhcyfbc";
    public static String filePath = new File("").getAbsolutePath() + "\\lib";

    private void onRun(String cmd) {
        File file = new File(filePath);
        onRun(cmd, file);
    }

    private void onRun(String cmd, File file) {
        onRun(cmd, file, null);
    }

    private void onRun(String cmd, CmdLinkable cmdLinkable) {
        File file = new File(filePath);
        onRun(cmd, file, cmdLinkable);
    }

    private void onRun(String cmd, File file, CmdLinkable cmdLinkable) {
        onRunCmd(cmd, file, new OnCmdBack() {
            @Override
            public void onCmdResult(int state, String res) {
                //结果回调
                if (cmdMsgable != null) {
                    cmdMsgable.onCmdMsgable(state, res);
                }
                if (cmdLinkable != null) {
                    cmdLinkable.onCmdState(state, res);
                }
            }
        });
    }

}
