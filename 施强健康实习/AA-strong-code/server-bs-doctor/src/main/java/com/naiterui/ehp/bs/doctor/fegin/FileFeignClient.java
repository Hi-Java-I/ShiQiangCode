package com.naiterui.ehp.bs.doctor.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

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

    @PostMapping(value = "/file/feign/upload/batch/common", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CommonResponse<List<String>> uploadWithFilesCommonForFeign(@RequestParam(value = "businessId", required = false) String businessId, @RequestParam("type") Integer type, @RequestPart("file") MultipartFile[] multipartFiles);
}
