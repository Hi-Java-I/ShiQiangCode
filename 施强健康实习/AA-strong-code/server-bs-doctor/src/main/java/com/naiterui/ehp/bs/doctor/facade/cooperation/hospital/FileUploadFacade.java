package com.naiterui.ehp.bs.doctor.facade.cooperation.hospital;

import cn.strong.storage.client.StorageClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.annotation.Resource;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/20
 * Time: 9:43
 * @author Administrator
 */
@Component
public class FileUploadFacade {

    private static final String STR_COOPERATION_HOSPITAL_EXCEL = "cooperationHospital/excel/%s.xlsx";

    @Resource
    private StorageClient storageClient;

    @Value("${file.url}")
    private String filePrefix;

    /**
     * 文件上传
     * @param fileName 文件路径
     * @param bytes 输入流
     */
    public String uploadStorageFile(String fileName, byte[] bytes){
       String filePath = String.format(STR_COOPERATION_HOSPITAL_EXCEL,fileName);
       return filePrefix+"/"+storageClient.upload(filePath, bytes);
    }
}
