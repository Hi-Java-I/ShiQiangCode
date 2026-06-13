package com.drstrong.health.im.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.message.remote.api.tccc.TcccCdrApi;
import com.drstrong.health.message.tccc.response.CrdCallerVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/12
 */
@Slf4j
@Component
public class MessageRemotePlus {

    @Resource
    private TcccCdrApi tcccCdrApi;

    public CrdCallerVo getSummaryCdr(Long crdId) {
        try {
            Result<CrdCallerVo> result = tcccCdrApi.getSummaryCdr(crdId);
            if (result.isSuccess()) {
                if (result.getData() == null) {
                    throw new BusinessException("获取通话信息为空");
                }
                return result.getData();
            } else {
                log.error("[消息服务调用异常:tcccCdrApi-getSummaryCdr] crdId:{},  result:{}", crdId, result.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[消息服务调用异常:tcccCdrApi-getSummaryCdr]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
