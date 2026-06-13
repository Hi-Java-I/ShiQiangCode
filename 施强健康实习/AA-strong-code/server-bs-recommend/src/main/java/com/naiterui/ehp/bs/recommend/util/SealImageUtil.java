package com.naiterui.ehp.bs.recommend.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;


/**
 * 电子签名印章图片生成
 *
 * @author guoyongxiang
 * @date 2019-07-26 17:12
 * @since 1.0.0
 */
@Slf4j
public class SealImageUtil {

    /**
     * 生成签名章图片(*.png)
     *
     * @param title
     * @param text
     * @param path
     * @throws IOException
     */
    public static boolean graphicsGeneration(String title, String text, String path) throws IOException {
        // 实际数据行数+标题+备注
        int imageWidth = 270;
        int imageHeight = 95;

        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        //g2d.setColor(Color.WHITE);
        //g2d.fillRect(0, 0, imageWidth, imageHeight);

        // ---------- 增加下面的代码使得背景透明 -----------------
        //image = g2d.getDeviceConfiguration().createCompatibleImage(imageWidth, imageHeight, Transparency.TRANSLUCENT);
        //g2d.dispose();
        //g2d = image.createGraphics();
        // ---------- 背景透明代码结束 -----------------
        Color red = new Color(237, 123, 117);
        g2d.setColor(red);
        g2d.setStroke(new BasicStroke(3.0f));

        // 画边框
        g2d.drawRect(5, 5, imageWidth - 5 * 2, imageHeight - 5 * 2);

        // 抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);//设置抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);


        // 设置字体
        Font font = new Font("楷体", Font.BOLD, 16);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics(font);

        int textWidth = fm.stringWidth(text);
        int textWidthX = (imageWidth - textWidth) / 2;
        g2d.drawString(text, textWidthX, 31);

        int titleWidth = fm.stringWidth(title);
        int widthX = (imageWidth - titleWidth) / 2;
        g2d.drawString(title, widthX, 55);
        g2d.dispose();

        File file = new File(path);
        FileUtils.forceMkdirParent(file);
        return ImageIO.write(image, "PNG", file);
    }


    /**
     * 生成签名章图片(*.png)，返回file
     *
     * @param title
     * @param text
     * @param path
     * @throws IOException
     */
    public static File graphicsGeneration2(String title, String text, String path) throws IOException {
        // 实际数据行数+标题+备注
        int imageWidth = 270;
        int imageHeight = 95;

        BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = image.createGraphics();
        //g2d.setColor(Color.WHITE);
        //g2d.fillRect(0, 0, imageWidth, imageHeight);

        // ---------- 增加下面的代码使得背景透明 -----------------
        //image = g2d.getDeviceConfiguration().createCompatibleImage(imageWidth, imageHeight, Transparency.TRANSLUCENT);
        //g2d.dispose();
        //g2d = image.createGraphics();
        // ---------- 背景透明代码结束 -----------------
        Color red = new Color(237, 123, 117);
        g2d.setColor(red);
        g2d.setStroke(new BasicStroke(3.0f));

        // 画边框
        g2d.drawRect(5, 5, imageWidth - 5 * 2, imageHeight - 5 * 2);

        // 抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);//设置抗锯齿
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);


        // 设置字体
        Font font = new Font("楷体", Font.BOLD, 16);
        g2d.setFont(font);
        FontMetrics fm = g2d.getFontMetrics(font);

        int textWidth = fm.stringWidth(text);
        int textWidthX = (imageWidth - textWidth) / 2;
        g2d.drawString(text, textWidthX, 31);

        int titleWidth = fm.stringWidth(title);
        int widthX = (imageWidth - titleWidth) / 2;
        g2d.drawString(title, widthX, 55);
        g2d.dispose();

        File file = new File(path);
        FileUtils.forceMkdirParent(file);
        ImageIO.write(image, "PNG", file);
        return file;
    }

    /**
     * 从网络Url中下载文件
     *
     * @param urlStr
     * @param fileName
     * @param savePath
     * @throws IOException
     */
    public static String downLoadFromUrl(String urlStr, String fileName, String savePath) {
        try {

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            // 设置超时间为3秒
            conn.setConnectTimeout(3 * 1000);
            // 防止屏蔽程序抓取而返回403错误
            conn.setRequestProperty("User-Agent", "Mozilla/4.0 (compatible; MSIE 5.0; Windows NT; DigExt)");

            // 得到输入流
            InputStream inputStream = conn.getInputStream();
            // 获取字节数组
            byte[] getData = readInputStream(inputStream);

            // 文件保存位置
            File saveDir = new File(savePath);
            if (!saveDir.exists()) {
                boolean mkdir = saveDir.mkdir();
                log.info("downLoadFromUrl文件不存在, 创建文件结果：{},{}", savePath, mkdir);
            }
            File file = new File(savePath + File.separator + fileName);
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(getData);
            if (fos != null) {
                fos.close();
            }
            if (inputStream != null) {
                inputStream.close();
            }
            log.info("downLoadFromUrl文件创建结果：{},{}", savePath, file.exists());
            return savePath + File.separator + fileName;
        } catch (Exception e) {
            log.info("downLoadFromUrl文件创建异常：{},{}", savePath, e);
        }
        return "";
    }

    /**
     * 从输入流中获取字节数组
     *
     * @param inputStream
     * @return
     * @throws IOException
     */
    public static byte[] readInputStream(InputStream inputStream) throws IOException {
        byte[] buffer = new byte[1024];
        int len = 0;
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        while ((len = inputStream.read(buffer)) != -1) {
            bos.write(buffer, 0, len);
        }
        bos.close();
        return bos.toByteArray();
    }
}
