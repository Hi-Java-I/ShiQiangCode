package com.naiterui.ehp.bs.cms.common.utils;

import java.io.IOException;

import org.apache.commons.fileupload.FileUploadException;
import org.im4java.core.ConvertCmd;
import org.im4java.core.GMOperation;
import org.im4java.core.IM4JavaException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <pre>
 *   图片工具类，可以支持压缩
 *   文件压缩需要在服务器上安装GraphicsMagick软件，推荐使用最新版本
 * </pre>
 */
public class ImageUtil {
	
    private static final Logger LOGGER = LoggerFactory.getLogger(ImageUtil.class);
    
    public static void compress(String inputPath, String outputPath, String size, String searchPath) throws FileUploadException {
        LOGGER.info("文件压缩 请求参数：inputPath = {}, outputPath = {}, size = {}", inputPath, outputPath, size);
        GMOperation operation = new GMOperation();
        operation.addImage(inputPath);
        operation.addRawArgs("-resize", size);
        operation.quality(80D);
        operation.addImage(outputPath);
        ConvertCmd convertCmd = new ConvertCmd(true);
        convertCmd.setSearchPath(searchPath);
        convertCmd.setAsyncMode(false);
        try {
            convertCmd.run(operation);
        } catch (IOException | InterruptedException | IM4JavaException e) {
            throw new FileUploadException(String.format("文件压缩失败 inputPath:%s inputPath:%s size:%s", inputPath, outputPath, size), e);
        }
    }

}
