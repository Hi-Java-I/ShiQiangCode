package com.naiterui.ehp.bs.cms.modules.file.utils;

import cn.strong.storage.client.StorageClient;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.SpringContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;


/**
 * @author JiaoYuSheng
 * @date 2022-03-14 15:22
 * @program server-bs-b2c
 */
@Slf4j
public class FileUrlUtil {

    private static final String TEMP = "temp";

    public static String replaceTemp(String image, String qiniuDomain,String needReplace ,String replace,StorageClient storageClient) throws BusinessException {
        String path = image;
        // 根据域名判断
        if (path.contains(qiniuDomain)){
            if (path.contains(TEMP)) {
                // storageClient 的操作都需要相对路径（且去除第一个'/'）
                String relativeURL = path.replace(qiniuDomain+"/","");
                if (storageClient.exists(relativeURL)){
                    String destPath = relativeURL.replace("temp", replace );
                    storageClient.copy(relativeURL,destPath,true);
                    path = destPath.replace(needReplace,"");
                }else {
                    log.error("此文件不存在 path:{}",path);
                    throw new BusinessException("sku 图片上传失败");
                }
            }else {
                path = path.replace(qiniuDomain + "/"+needReplace,"");
            }
        }else {
            //如果是上传的
            if (path.contains(TEMP)) {
                File srcFile = new File(path);
                String destPath = path.replace("temp", replace );
                File destFile = new File(destPath);
                try {
                    FileUtils.copyFile(srcFile, destFile);
                } catch (IOException e) {
                    log.error("文件复制失败 inputPath:{} outputPath:{}", srcFile, destFile, e);
                    throw new BusinessException("sku 图片上传失败", e);
                }
                path = destPath;
            }
        }
        return path;
    }
}
