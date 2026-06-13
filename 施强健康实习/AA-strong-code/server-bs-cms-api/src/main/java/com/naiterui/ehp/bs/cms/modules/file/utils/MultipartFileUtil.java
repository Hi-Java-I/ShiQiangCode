package com.naiterui.ehp.bs.cms.modules.file.utils;

import cn.hutool.core.img.Img;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;

/**
 * @author lx
 * @date 2023/1/3 15:01
 */
@Slf4j
@Component
public class MultipartFileUtil {

    private static Long compressImageStartSize;

    @Value("${compress.image.size.start}")
    public void setCompressImageStartSize(Long compressImageStartSize) {
        MultipartFileUtil.compressImageStartSize = compressImageStartSize;
    }

    private static Long compressImageAfterSize;

    @Value("${compress.image.size.after}")
    public void setCompressImageAfterSize(Long compressImageAfterSize) {
        MultipartFileUtil.compressImageAfterSize = compressImageAfterSize;
    }

    private static Boolean compressImageSwitch;

    @Value("${compress.image.switch}")
    public void setCompressImageSwitch(Boolean compressImageSwitch) {
        MultipartFileUtil.compressImageSwitch = compressImageSwitch;
    }

    /**
     * 获取文件后缀名
     *
     * @param multipartFile 多部分文件
     * @return {@link String}
     */
    public static String getSuffix(MultipartFile multipartFile){
        if (multipartFile == null) {
            throw new IllegalArgumentException("multipartFile can not be null");
        }
        if (StringUtils.isEmpty(multipartFile.getOriginalFilename())) {
            throw new IllegalArgumentException("get multipartFile original filename failed");
        }
        return multipartFile.getOriginalFilename().substring(multipartFile.getOriginalFilename().lastIndexOf("."));
    }

    /**
     * 压缩图片返回压缩流
     */
    public static InputStream compressImage(MultipartFile file) throws IOException {
        try {
            long size = file.getSize();
            if (Boolean.TRUE.equals(compressImageSwitch) && compressImageStartSize < size) {
                log.info("压缩图片开始:{}-{}K", new Date(), size / 1024);
                double quality = (double) compressImageAfterSize / size;

                //压缩图片
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                Img.from(file.getInputStream())
                        .setQuality(quality)
                        .write(byteArrayOutputStream);
                byte[] bytes = byteArrayOutputStream.toByteArray();
                log.info("压缩图片结束:{}-{}K", new Date(), bytes.length / 1024);
                return new ByteArrayInputStream(bytes);
            }
        } catch (Exception e) {
            log.error("压缩图片失败", e);
        }
        return file.getInputStream();
    }
}
