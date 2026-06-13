package com.naiterui.ehp.bs.patient.utils;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;

import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import org.slf4j.LoggerFactory;

/**
 * 处理系统中的文件上传和下载的公共服务类
 * <P>File name : AttchmentHandle.java </P>
 * <P>Author : zhouyanxin </P>
 * <P>Date : 2014-9-28 </P>
 */
@Service
public class AttchmentHandle {

    private static final Logger LOGGER = LoggerFactory.getLogger(AttchmentHandle.class);

    @Autowired
    private AttchmentTypes attchmentType;

    private String path;

    public AttchmentHandle() {
        // this.path =
        // "/"+this.getClass().getClassLoader().getResource("/").toString().replace("/classes/",
        // PropertyValueConstants.ATTCHMENT_POSITON).substring(6);
        this.path = ConfigKeyUtil.getString("baseUpload");
    }

    public static void resizeImage(InputStream in, String fileSuffix, File destFile, int w, int h) throws IOException {
        FileOutputStream out = null;
        try {
            Image img = ImageIO.read(in);
            int width = img.getWidth(null);
            int height = img.getHeight(null);
            if (width / height > 1) {
                h = height * w / width;
            } else {
                w = width * h / height;
            }
            BufferedImage image = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            image.getGraphics().drawImage(img.getScaledInstance(w, h, Image.SCALE_SMOOTH), 0, 0, w, h, null); // 绘制缩小后的图

            out = org.apache.commons.io.FileUtils.openOutputStream(destFile);// 输出到文件流
            ImageIO.write(image, fileSuffix.substring(1), out);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    public String[] upload(Integer[] types, MultipartFile[] files, boolean resize, String... parameters) {
        List<String> paths = null;
        if (files != null && files.length > 0) {
            paths = new ArrayList<>();
            for (int i = 0; i < files.length; i++) {
                MultipartFile f = files[i];
                Integer attType = types[i];
                if (f != null && !f.isEmpty()) {
                    String url = this.attchmentType.getAttURI(attType, parameters);
                    LOGGER.debug("url:" + url);
                    String fileType = f.getContentType();
                    String fileSuffix = ".jpg";
                    switch (fileType) {
                        case "image/jpeg":
                            fileSuffix = ".jpg";
                            break;
                        case "image/png":
                            fileSuffix = ".png";
                            break;
                        case "image/bmp":
                            fileSuffix = ".bmp";
                            break;
                        case "image/gif":
                            fileSuffix = ".gif";
                            break;
                    }

                    String finalName = String.valueOf(System.currentTimeMillis()) + fileSuffix;
                    String dirFile = this.path + url;

                    File file = new File(dirFile, finalName);
                    try {
                        if (resize) {
                            resizeImage(f.getInputStream(), fileSuffix, file, 800, 600);
                        } else {
                            FileUtils.copyInputStreamToFile(f.getInputStream(), file);
                        }
                    } catch (IOException e) {
                        LOGGER.error(e.getLocalizedMessage(), e);
                    }
                    paths.add(url + finalName);
                }
            }
            return paths.isEmpty() ? null : paths.toArray(new String[paths.size()]);
        }
        return null;
    }

    public String upload(Integer type, MultipartFile multipartFile, boolean compress, String... parameters) {
        return this.upload(new Integer[]{ type }, new MultipartFile[]{ multipartFile }, compress, parameters)[0];

    }
}
