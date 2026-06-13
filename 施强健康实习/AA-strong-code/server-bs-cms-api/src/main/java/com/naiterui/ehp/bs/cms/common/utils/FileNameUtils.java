package com.naiterui.ehp.bs.cms.common.utils;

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
        String[] strArray = originalFilename.split("\\.");
        String suffix = strArray[strArray.length - 1];
        String uuidStr = UUID.randomUUID().toString().replace("-", "");
        return uuidStr + "." + suffix;
    }

}