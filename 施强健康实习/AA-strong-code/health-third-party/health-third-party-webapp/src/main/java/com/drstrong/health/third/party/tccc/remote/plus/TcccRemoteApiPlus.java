package com.drstrong.health.third.party.tccc.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.third.party.tccc.remote.TcccRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

@Component
@Slf4j
public class TcccRemoteApiPlus {
    @Resource
    private TcccRemoteApi tcccRemoteApi;
    /**
     * 根据 sessionId 查询 TCCC 通话记录（带日志和异常封装）
     *
     * @param sessionId 腾讯云呼叫中心会话 ID
     * @return Result<CallDetailRecordVO>
     */
    public Result<CallDetailRecordVO> getBySessionId(String sessionId) {
        try {
            Result<CallDetailRecordVO> result = tcccRemoteApi.getBySessionId(sessionId);
            log.info("invoke TcccRemoteApi.getBySessionId success, sessionId={}, result={}", sessionId, result);
            return result;
        } catch (Exception e) {
            log.error("invoke TcccRemoteApi.getBySessionId error, sessionId={}", sessionId, e);
            throw new BusinessException("远程查询TCCC通话记录异常");
        }
    }
}
