package com.drstrong.health.consumer.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author guoyongxiang
 * @date 2019-07-11 15:26
 * @since 1.0.0
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FILE, path = "/file")
@Component
public interface FileFeignClient {

    /**
     * 根据url下载图片，再上传文件到七牛云
     *
     * @param downloadUrl 下载文件url
     * @param uploadUrl 上传到七牛云文件路径
     * @return
     */
    @PostMapping("/upload-with-url")
    CommonResponse uploadWithUrl(@RequestParam("downloadUrl") String downloadUrl,
                                 @RequestParam("uploadUrl") String uploadUrl);

    @PostMapping("/ping")
    CommonResponse ping(@RequestParam("downloadUrl") String downloadUrl,@RequestParam("uploadUrl") String uploadUrl);
}
