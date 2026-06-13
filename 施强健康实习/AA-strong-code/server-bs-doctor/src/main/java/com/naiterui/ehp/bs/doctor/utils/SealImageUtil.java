package com.naiterui.ehp.bs.doctor.utils;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;


/**
 * 电子签名印章图片生成
 *
 * @author guoyongxiang
 * @date 2019-07-26 17:12
 * @since 1.0.0
 */
public class SealImageUtil {

    /**
     * 生成签名章图片(*.png)
     *
     * @param title
     * @param text
     * @param path
     *
     * @throws IOException
     */
    public static boolean graphicsGeneration(String title, String text, String path) throws IOException {
        // 实际数据行数+标题+备注
        int imageWidth = 235;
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
}
