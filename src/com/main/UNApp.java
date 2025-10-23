package com.main;

import com.configure.SYConfig;
import com.drew.imaging.ImageProcessingException;
import com.drew.imaging.jpeg.JpegMetadataReader;
import com.drew.imaging.jpeg.JpegProcessingException;
import com.drew.metadata.Directory;
import com.drew.metadata.Metadata;
import com.drew.metadata.Tag;
import com.sign.command.ApkManager;

import java.io.File;
import java.io.IOException;

/**
 * 解压apk
 */
public class UNApp {
    public static void main(String[] args) {
        signApk();
        //testRedImg();
    }

    //读取图片
    public static void testRedImg() {
        String imagePath = "path_to_your_image.jpg";
        File img = new File("D:\\yw_1222_baichuan.jpg");
        //img=new File("D:/tab_gold.png");
        System.out.println("File Name:" + img.getName());
        Metadata metadata = null;
        try {
            //metadata = ImageMetadataReader.readMetadata(img);
             metadata = JpegMetadataReader.readMetadata(img);
        } catch (JpegProcessingException e) {
            System.out.println("读取失败1：" + e.getMessage());
        } catch (IOException e) {
            System.out.println("读取失败2：" + e.getMessage());
        } catch (ImageProcessingException e) {
            System.out.println("读取失败3：" + e.getMessage());
        }
        if (metadata == null) {
            return;
        }
        System.out.println("Directory Count: " + metadata.getDirectoryCount());
        //输出所有附加属性数据 getDirectories
        for (Directory directory : metadata.getDirectories()) {
            System.out.println("******\t" + directory.getName() + "\t******");
            for (Tag tag : directory.getTags()) {
                System.out.println(tag);
                System.out.println(tag.getTagName() + ":" + tag.getDescription());
            }
        }

    }

    private static String rootpath = "D:\\apk\\test2\\";
    private static String apkPathStr = rootpath + "test.apk";
    private static String unApkPathStr = rootpath + "untest";

    private static void unApk() {
        //解压apk
        unApk(apkPathStr, unApkPathStr);
    }

    private static void signApk() {
        //新的app（未签名）
        String notSignApk = rootpath + "test_notsign.apk";
        //新的app（已签名）
        String signApk = rootpath + "test_sign.apk";//签名之后的apk
        newApk(unApkPathStr, notSignApk, signApk);
    }


    //打包和签名apk
    private static void newApk(String unApkPath, String notSignApk, String signApk) {
        //fileCreate(notSignApk);
        //fileCreate(signApk);
        //打包
        ApkManager.fileToApk(notSignApk, unApkPath);
        //设置apk
        String[] apks = new String[2];
        apks[0] = notSignApk;//未签名的apk
        apks[1] = signApk;//签名之后的apk
        //签名
        ApkManager.apkSign(SYConfig.getJarsigner(), SYConfig.getKeys(), apks);
    }


    /**
     * @param apkPath   apk路径
     * @param unApkPath apk解压后目录
     */
    private static void unApk(String apkPath, String unApkPath) {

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


}
