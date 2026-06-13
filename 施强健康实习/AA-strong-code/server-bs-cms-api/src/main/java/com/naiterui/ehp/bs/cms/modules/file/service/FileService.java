package com.naiterui.ehp.bs.cms.modules.file.service;

import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.excel.dto.ExportInfoDTO;
import com.naiterui.ehp.bs.cms.modules.file.enums.FileUploadEnum;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface FileService {
    /**
     * 文件上传
     *
     * @param type           文件业务类型  {@link FileUploadEnum}
     * @param multipartFiles 需上传的文件
     * @return 上传完成后的图片 url
     * @throws BusinessException 上传问价失败异常
     * @author liuqiuyi
     * @date 2021/12/16 10:26
     */
    List<String> uploadWithFiles(Integer type, MultipartFile[] multipartFiles) throws BusinessException;

    /**
     * 文件上传
     */
    List<String> uploadWithFilesAndParam(Integer type, MultipartFile[] multipartFiles, String param, Boolean compress) throws BusinessException;

    /**
     * 上传医生端banner轮播图
     *
     * @param multipartFile 文件
     * @return {@link String}
     */
    String uploadDoctorBanner(MultipartFile multipartFile);


    ExportInfoDTO uploadExcel(InputStream inputStream,String fileName);


    void deleteFile(String key);
}
