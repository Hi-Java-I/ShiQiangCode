package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.product.model.request.ByteUploadRequest;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 文件上传 feign接口
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:08 2025/3/19
 * @description ：文件上传 feign接口
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FILE)
public interface FileFeignClient {

    @PostMapping(value = "/file/upload/batch", consumes = "multipart/form-data")
    CommonResponse<List<String>> uploadWithFiles(@RequestPart(value = "groupId", required = false) String groupId,
                                                 @RequestPart("type") Integer type,
                                                 @RequestPart("files") MultipartFile[] multipartFiles);


    @PostMapping("/file/upload/byte")
    @ApiOperation(value = "根据字节上传文件", httpMethod = "POST")
    CommonResponse<List<String>> uploadWithByteFiles(@RequestBody ByteUploadRequest byteUploadRequest);
}
