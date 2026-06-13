package com.drstrong.health.third.party.face.tencent.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.his.feign.InnerFileRemoteFeign;
import com.drstrong.health.third.party.his.feign.model.ByteUploadRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/9/7
 */
@Slf4j
@Component
public class FileRemotePlus {

    @Resource
    InnerFileRemoteFeign innerFileRemoteFeign;

    public List<String> uploadWithFiles(ByteUploadRequest byteUploadRequest) {
        try {
            CommonResponse<List<String>> result = innerFileRemoteFeign.uploadWithFiles(byteUploadRequest);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("上传文件信息失败");
                }
                return result.getData();
            } else {
                log.error("[FILE服务调用异常:innerFileRemoteFeign-uploadWithFiles] byteUploadRequest :{},result:{}", byteUploadRequest, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[FILE服务调用异常:innerFileRemoteFeign-uploadWithFiles]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
