package com.drstrong.health.user.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.user.feign.FileFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * 文件上传feign plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:06 2025/3/19
 * @description ：文件上传feign plus
 */
@Component
@Slf4j
public class FileRemotePlus {

    @Resource
    private FileFeignClient fileFeignClient;

    public List<String> uploadWithFiles(String groupId, Integer type, MultipartFile[] multipartFiles) {
        try {
            CommonResponse<List<String>> result = fileFeignClient.uploadWithFiles(groupId, type, multipartFiles);
            if (!result.isSuccess()) {
                log.error("文件上传失败, result:{}", result);
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
            log.info("文件上传成功, result:{}", result);
            return result.getData();
        }catch (Exception e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
