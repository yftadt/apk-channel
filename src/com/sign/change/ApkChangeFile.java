package com.sign.change;

import org.dom4j.Document;
import org.dom4j.DocumentException;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.dom4j.io.XMLWriter;
import org.dom4j.tree.DefaultAttribute;

import java.awt.Image;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * 替换文件
 * Created by Administrator on 2021/2/3 0003.
 */
public class ApkChangeFile {
    // 修改string文件
    public static void changeString(String changeFile, Map<String, String> datas) throws DocumentException, IOException {
        if (datas == null || datas.size() == 0) {
            return;
        }
        String configurationPath = changeFile + "//res//values//strings.xml";
        SAXReader reader = new SAXReader();

        Document document = reader.read(new File(configurationPath));
        Element root = document.getRootElement();
        List nodes = root.elements("string");
        for (Iterator it = nodes.iterator(); it.hasNext(); ) {
            Element elm = (Element) it.next();
            String name = elm.attributeValue("name");
            String value = datas.get(name);
            if (value != null) {
                elm.setText(value);
            }
        }
        XMLWriter output = new XMLWriter(new FileWriter(new File(
                configurationPath)));
        output.write(document);
        output.close();
        System.out.println("修改string文件成功");

    }


    // 修改Manifest文件
    @SuppressWarnings("deprecation")
    public static void changeManifest(String changeFile, Map<String, String> datas) throws IOException, DocumentException {
        if (datas == null || datas.size() == 0) {
            return;
        }
        String configurationPath = changeFile + "//AndroidManifest.xml";
        SAXReader reader = new SAXReader();

        Document document = reader.read(new File(configurationPath));
        Element root = document.getRootElement();
        Element element = root.element("application");
        List nodes = element.elements("meta-data");
        for (Iterator it = nodes.iterator(); it.hasNext(); ) {
            Element elm = (Element) it.next();
            String name = elm.attributeValue("name");
            String value = datas.get(name);
            if (value != null) {
                List<DefaultAttribute> attris = elm.attributes();
                for (int j = 0; j < attris.size(); j++) {
                    DefaultAttribute attri = attris.get(j);
                    String attriQualifiedName = attri.getQualifiedName();
                    String attriName = attri.getName();
                    String attriValue = attri.getValue();
                    if ("android:value".equals(attriQualifiedName)) {
                        attri.setValue(value);
                        datas.remove(name);
                        System.out.println("修改渠道包==>" + value);
                    }
                }
                if (datas.size() == 0) {
                    break;
                }
            }
        }
        XMLWriter output = new XMLWriter(new FileWriter(new File(
                configurationPath)));
        output.write(document);
        output.close();
        System.out.println("修改Manifest文件成功");

    }

    private String[] logos = new String[]{"drawable-ldpi", "drawable-mdpi",
            "drawable-hdpi", "drawable-xhdpi", "drawable-xxhdpi"};
    private int[] size = new int[]{36, 48, 72, 96, 144};

    // 修改图片
    public void changLogo(String changeFile, String logoName, String img) throws IOException {
        System.out.println("修改图片成功");

    }

    /**
     * @param imgUrl  获得图片的路径
     * @param urls    输出图片的路径
     * @param measure 图片缩小尺寸
     * @throws IOException
     */
    public void getBitmap(String imgUrl, String[] urls, int[] measure)
            throws IOException {
        URL url = new URL(imgUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(20 * 1000);
        // 通过输入流获取图片数据
        java.io.InputStream inStream = conn.getInputStream();
        BufferedImage bufferedImage = ImageIO.read(inStream);
        for (int i = 0; i < urls.length; i++) {
            writeImage(bufferedImage, urls[i], measure[i], measure[i]);
        }

    }

    // 从本地读取
    public void getImage(String imgUrl, String[] urls, int[] measure)
            throws IOException {
        File file = new File(imgUrl);
        BufferedImage bufferedImage = ImageIO.read(file);
        for (int i = 0; i < urls.length; i++) {
            writeImage(bufferedImage, urls[i], measure[i], measure[i]);
        }
    }

    public void writeImage(BufferedImage bufferedImage, String url, int width,
                           int height) throws IOException {
        double widthRatio = 0.0;
        double heightRatio = 0.0;
        File file = new File(url);
        if (width == 0) {
            // 不裁剪
            ImageIO.write(bufferedImage, "png", file);
            return;
        }
        Image Itemp = bufferedImage.getScaledInstance(width, height,
                bufferedImage.SCALE_SMOOTH);
        widthRatio = (double) height / bufferedImage.getWidth();
        heightRatio = (double) width / bufferedImage.getHeight();
        AffineTransformOp op = new AffineTransformOp(
                AffineTransform.getScaleInstance(widthRatio, heightRatio), null);
        Itemp = op.filter(bufferedImage, null);
        ImageIO.write((BufferedImage) Itemp, "png", file);
    }
}
