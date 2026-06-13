package com.drstrong.health.third.party.his.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.his.feign.model.ByteUploadRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 文件服务的远程接口
 *
 * @author liuqiuyi
 * @date 2023/3/6 14:30
 */
@FeignClient(name = ServiceNameConstants.HEALTH_FILE)
public interface InnerFileRemoteFeign {
    /**
     * 批量上传文件
     *
     * @author liuqiuyi
     * @date 2023/3/6 14:32
     */
    @PostMapping("/file/upload/byte")
    CommonResponse<List<String>> uploadWithFiles(@RequestBody ByteUploadRequest byteUploadRequest);
}
