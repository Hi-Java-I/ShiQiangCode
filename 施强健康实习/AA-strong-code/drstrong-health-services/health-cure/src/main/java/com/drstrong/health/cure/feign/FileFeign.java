package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@FeignClient(name = ServiceNameConstants.HEALTH_FILE)
public interface FileFeign {

    /**
     * 图片上传
     * @param groupId
     * @param type
     * @param multipartFiles
     * @return
     */
    @PostMapping(value = "/file/upload/batch", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    CommonResponse<List<String>> uploadWithFiles(@RequestParam(value = "groupId", required = false) String groupId
            , @RequestParam("type") Integer type, @RequestPart("files") MultipartFile[] multipartFiles);

}
