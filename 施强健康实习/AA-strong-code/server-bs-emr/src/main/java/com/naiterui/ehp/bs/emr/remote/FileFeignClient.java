package com.naiterui.ehp.bs.emr.remote;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * file 服务的远程接口
 *
 * @author liuqiuyi
 * @date 2024/2/22 16:39
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FILE)
public interface FileFeignClient {
    @PostMapping("/file/upload-with-url")
    CommonResponse uploadWithUrl(@RequestParam("downloadUrl") String downloadUrl, @RequestParam("uploadUrl") String uploadUrl);
}
