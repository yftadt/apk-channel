package com.sign.command;

import com.file.EXE4J;
import org.junit.Test;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;

//解压，打包，签名 （要废弃调）
public class ApkManager {

    //测试apk解压
    @Test
    public void testApkUnzZip() {
        String path = new File("").getAbsolutePath();
        //F:\java_code\ApkChannel\siyu_2.0.9.apk
        String apkPath = path + "\\" + "siyu_2.0.9.apk";
        System.out.println("app==>" + apkPath);
        String unApkPath = path + "\\unApk";
        System.out.println("app==>" + unApkPath);
        apkUnzZip(apkPath, unApkPath);
    }

    //测试apk打包
    @Test
    public void testFileToApk() {
        String path = new File("").getAbsolutePath();
        String apkPath = path + "\\" + "siyu.apk";
        String directoryPath = path + "\\unApk";
        fileToApk(apkPath, directoryPath);
    }

    //测试apk打包
    @Test
    public void testApkSign() {
        String path = new File("").getAbsolutePath();
        //签名文件
        String jarsigner = "E:\\android_studio_installer\\sdk\\build-tools\\29.0.3\\apksigner";
        String[] keys = new String[4];
        keys[0] = path + "\\" + "lbsp.keykjsh";//签名文件
        keys[1] = "lbspyss546400...";//密码
        keys[2] = "lbsp.keydhjashj";//别名
        keys[3] = "lbspyss585821...";//别名密码
        //
        String[] apks = new String[2];
        apks[0] = path + "\\" + "siyu.apk";//要签名的apk
        apks[1] = path + "\\" + "siyu_sign.apk";//签名之后的apk
        //
        apkSign(jarsigner, keys, apks);
    }

    // 执行的apktool的文件目录
    public static String filePath = new File("").getAbsolutePath() + "\\lib";

    /**
     * 解压（反编译）
     *
     * @param apkPath   apk路径
     * @param unApkFile apk解压路径
     * @return
     */
    public static boolean apkUnzZip(String apkPath, String unApkFile) {
        try {
            // 1 解压 2.0以下
            // String cmd = "cmd.exe /c apktool d  -f " + apkPath + " " + unApkFile;
            //1 解压 2.0
            String cmd2 = "cmd.exe /c apktool d [-s] -f " + apkPath + " -o " + unApkFile;
            File file = new File(filePath);
            Process process = Runtime.getRuntime().exec(cmd2, null, file);
            print(process.getInputStream());
            int code = process.waitFor();
            if (code != 0) {
                System.out.println("解压失败。。。");
                return false;
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        } catch (InterruptedException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * @param apkPath          apk名称（全名称 包括路径）
     * @param apkDirectoryPath 反编译后项目目录
     * @return
     */
    public static boolean fileToApk(String apkPath, String apkDirectoryPath) {
        File file = new File(filePath);
        //
        //String cmd = "cmd.exe /c apktool b " + unApkFile + " " + apkPath;
        //apktool b -o 新apk名称.apk 反编译后项目目录
        String cmd2 = "cmd.exe /c apktool b -o " + apkPath + " " + apkDirectoryPath;
        System.out.println("app==>" + cmd2);
        Process process = null;
        try {
            process = Runtime.getRuntime().exec(cmd2, null, file);
            print(process.getInputStream());
            if (process.waitFor() != 0) {
                System.out.println("打包失败0。。。");
                return false;
            }
            return true;
        } catch (IOException e) {
            System.out.println("打包失败1。。。" + e.getMessage());
            return false;
        } catch (InterruptedException e) {
            System.out.println("打包失败2。。。" + e.getMessage());
            return false;
        }
    }

    //命令输出信息
    public static String cmdMsg;

    /**
     * @param jarsigner jarsigner命令目录
     * @param keys      签名文件相关[签名文件，签名密码，别名，别名密码]
     * @param apks      apk[未签名的apk,新的apk]
     */
    public static boolean apkSign(String jarsigner, String[] keys, String[] apks) {
        boolean isSuccess = false;
        cmdMsg = "";
        String msg = "";
        // apksigner sign --ks (签名地址) --ks-key-alias (别名) --out (签名后的apk地址) (待签名apk地址)
        String cmd2 = "cmd.exe /c " + jarsigner
                + "  sign --ks " + keys[0]
                + "  --ks-key-alias " + keys[2]
                + " --out " + apks[1] + " " + apks[0];
        System.out.println("app==>" + cmd2);
        Process process = null;
        try {
            // cmd.exe 指定在目录中
            // File com.file = new File(filePath);
            // process = Runtime.getRuntime().exec(cmd2, null, com.file);
            process = Runtime.getRuntime().exec(cmd2);
            ArrayList dataKeys = new ArrayList();
            dataKeys.add("Keystore password for signer");
            dataKeys.add("\"" + keys[2] + "\"" + " password for signer");
            ArrayList dataValues = new ArrayList();
            dataValues.add(keys[1]);
            dataValues.add(keys[3]);
            print(process, dataKeys, dataValues);
            int state = process.waitFor();
            if (state != 0) {
                System.out.println("签名失败！！！=>" + state);
                //删除临时存在的
                File unsignedApk = new File(apks[1]);
                if (unsignedApk.exists()) {
                    unsignedApk.delete();
                }
            } else {
                isSuccess = true;
                System.out.println("签名成功！！！=>" + state);
                //删除未签名的
//                File unsignedApk = new File(apks[0]);
//                if (unsignedApk.exists()) {
//                    unsignedApk.delete();
//                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            msg = e.getMessage();
        } catch (InterruptedException e) {
            e.printStackTrace();
            if (msg.equals("")) {
                msg = e.getMessage();
            } else {
                msg = msg + "\n" + e.getMessage();
            }
        }
        cmdMsg = msg;
        return isSuccess;
    }

    /**
     * 要使用 java 1.8 的jre 作为cmd运行环境  可得到 md5 信息，其它的jdk版本貌似不行
     *
     * @param keys 签名文件相关[签名文件，签名密码]
     * @return
     */
    public static void apkSignFileMsg(String[] keys) {
        cmdMsg = "";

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
            cmdMsg = print(command, file);
            System.out.println("apkSignMsg=" + cmdMsg);
        } else {
            //编译器运行时 使用 UTF-8
            String codeType = "-J-Dfile.encoding=UTF-8";
            //keytool -list -v -keystore test.keystore
            String command = "keytool " + codeType + " -list -v -keystore " + keys[0] + " -storepass " + keys[1];
            cmdMsg = print(command, null);
            System.out.println("apkSignMsg=" + cmdMsg);
        }

    }

    /**
     * @param command 命令
     * @param file    运行指定目录的命令  指令前最好加 cmd.exe
     * @return
     */
    private static String print(String command, File file) {
        System.out.println("command=" + command);
        String msg = "";
        try {
            // 创建一个进程来执行命令
            Runtime runtime = Runtime.getRuntime();
            Process process = null;
            if (file == null) {
                process = runtime.exec(command);
            } else {
                process = runtime.exec(command, null, file);
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line;
            // 读取输出结果
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty()) {
                    continue;
                }
                if (msg.isEmpty()) {
                    msg = line;
                } else {
                    msg += "\n" + line;
                }
                System.out.println(line);
            }
            // 等待进程完成
            process.waitFor();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            System.out.println("--->" + e.getMessage());
            msg = e.getMessage();
        }
        return msg;
    }

    /**
     * 打印和输入命令
     *
     * @param process
     * @param dataKeys
     * @param dataValues
     */
    private static void print(Process process, ArrayList<String> dataKeys, ArrayList<String> dataValues) {
        InputStream in = process.getInputStream();

        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(in));
            String temp = null;
            while ((temp = reader.readLine()) != null) {
                System.out.println("cmd输出===>" + temp);
                if (dataKeys == null || dataKeys.size() == 0) {
                    continue;
                }
                if (temp == null) {
                    temp = "";
                }
                int j = -1;
                for (int i = 0; i < dataKeys.size(); i++) {
                    String key = dataKeys.get(i);
                    if (temp.contains(key)) {
                        j = i;
                        dataKeys.remove(j);
                        System.out.println("dataKeys匹配到===>" + temp);
                        break;
                    }
                }
                if (j >= 0) {
                    String value = dataValues.get(j);
                    System.out.println("dataValues取值写入：" + value);
                    dataValues.remove(j);
                    //
                    BufferedWriter bout = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));
                    bout.write(value);
                    bout.newLine();
                    bout.flush();
                }

            }
            System.out.println("结束");
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("异常" + e.getMessage());
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private static void print(InputStream in) {
        BufferedReader reader = null;
        try {
            reader = new BufferedReader(new InputStreamReader(in));
            String temp = null;
            while ((temp = reader.readLine()) != null) {
                System.out.println(temp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

}
