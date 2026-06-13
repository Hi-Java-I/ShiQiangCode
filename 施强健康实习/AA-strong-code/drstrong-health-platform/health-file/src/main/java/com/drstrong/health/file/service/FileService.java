package com.drstrong.health.file.service;


import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.file.enums.FileBusinessTypeEnum;
import com.drstrong.health.file.vo.FileVO;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface FileService {

    /**
     * 根据url下载图片，再上传文件到七牛云
     *
     * @param downloadUrl 下载文件url
     * @param uploadUrl 上传到七牛云文件路径,没有域名和端口号
     * @return
     */
    CommonResponse uploadWithUrl(String downloadUrl,String uploadUrl);

    /**
     * 文件上传
     *
     *
     * @param groupId
     * @param type 文件业务类型  {@link FileBusinessTypeEnum}
     * @param multipartFiles
     * @return
     */
    CommonResponse<List<String>> uploadWithFiles(String groupId, Integer type, MultipartFile[] multipartFiles);

    CommonResponse<List<String>> uploadWithFilesCommon(String businessId, Integer type, MultipartFile[] multipartFiles);

    /**
     * 按照字节上传文件，且不校验token
     * <p> 有一些是定时任务触发，服务内调用的，没有token </>
     *
     * @author liuqiuyi
     * @date 2023/4/19 10:22
     */
    CommonResponse<List<String>> uploadWithByteFiles(Integer type, String filePostfix, Object[] obj, byte[] data);


    /**
     * 文件上传返回默认名
     */
    Result<List<FileVO>> uploadFilesWithDefaultName(String groupId, Integer type, MultipartFile[] multipartFiles);
}
