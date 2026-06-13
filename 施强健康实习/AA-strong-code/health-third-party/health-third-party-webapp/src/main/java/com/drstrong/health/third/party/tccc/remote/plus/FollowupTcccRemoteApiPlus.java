package com.drstrong.health.third.party.tccc.remote.plus;

import cn.strong.common.base.Result;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.third.party.tccc.remote.FollowupTcccRemoteApi;
import com.drstrong.health.third.party.tccc.response.CallBackResponse;
import com.drstrong.health.third.party.tccc.response.FollowupCallAudioResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 随访系统tccc远程api装饰
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 16:47 2024/12/11
 * @description ：随访系统tccc远程api装饰
 */
@Component
@Slf4j
public class FollowupTcccRemoteApiPlus {

    @Resource
    private FollowupTcccRemoteApi followupTcccRemoteApi;

    public CallBackResponse callback(String action, Map<String, Object> params) {
        try {
            CallBackResponse callback = followupTcccRemoteApi.callback(action, params);
            log.info("invoke TcccRemotePlusService.callback success, action={}, param={}, callback={}",action, params, callback);
            return callback;
        }catch (Exception e){
            log.error("invoke TcccRemotePlusService.callback() an error occurred!", e);
            throw new BusinessException("虚拟电话回调异常");
        }
    }

    public Result<FollowupCallAudioResponse> getFollowBySessionId(String sessionId) {
        try {
            Result<FollowupCallAudioResponse> data = followupTcccRemoteApi.getFollowBySessionId(sessionId);
            log.info("invoke TcccRemotePlusService.getFollowBySessionId success, sessionId={}",data.getData());
            return data;
        }catch (Exception e){
            log.error("invoke TcccRemotePlusService.getFollowBySessionId() an error occurred!", e);
            throw new BusinessException("查询随访录音记录异常");
        }
    }
}
