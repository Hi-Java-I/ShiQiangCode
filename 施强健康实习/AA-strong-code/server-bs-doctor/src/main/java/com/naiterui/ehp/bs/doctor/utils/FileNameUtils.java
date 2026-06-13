package com.naiterui.ehp.bs.doctor.utils;

import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public class FileNameUtils {
    public static String generateName(MultipartFile multipartFile) {
        if (multipartFile == null) {
            throw new IllegalArgumentException("multipartFile can not be null");
        }
        String originalFilename = multipartFile.getOriginalFilename();
        if (StringUtils.isEmpty(originalFilename)) {
            throw new IllegalArgumentException("invalid multipartFile");
        }
        String uuidStr = UUID.randomUUID().toString().replace("-", "");
        if (!originalFilename.contains(".")){
            // app端上传的图片，从originalFilename中获取不到后缀名
            return uuidStr;
        }
        String[] strArray = originalFilename.split("\\.");
        String suffix = strArray[strArray.length - 1];
        return uuidStr + "." + suffix;
    }

    public static String getFileNameFormUrlStr(String urlStr) {
        if (StringUtils.isEmpty(urlStr)) {
            throw new IllegalArgumentException("urlStr can not be null or '' ");
        }
        String[] strArray = urlStr.split("/");
        return strArray[strArray.length - 1];
    }

}
