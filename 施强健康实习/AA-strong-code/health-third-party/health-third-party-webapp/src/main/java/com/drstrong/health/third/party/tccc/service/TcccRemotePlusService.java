package com.drstrong.health.third.party.tccc.service;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.tccc.CallDetailRecordVO;
import com.drstrong.health.third.party.model.route.constant.RouteConstant;
import com.drstrong.health.third.party.model.route.request.RouteCallbackRequest;
import com.drstrong.health.third.party.tccc.enums.TcccActionEnums;
import com.drstrong.health.third.party.tccc.remote.TcccRemoteApi;
import com.drstrong.health.third.party.tccc.remote.plus.FollowupTcccRemoteApiPlus;
import com.drstrong.health.third.party.tccc.remote.plus.TcccRemoteApiPlus;
import com.drstrong.health.third.party.tccc.request.TcccCallBackRequest;
import com.drstrong.health.third.party.tccc.response.CallBackResponse;
import com.drstrong.health.third.party.tccc.response.FollowupCallAudioResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class TcccRemotePlusService {

    @Autowired
    private TcccRemoteApi tcccRemoteApi;

    @Autowired
    private TcccRemoteApiPlus tcccRemoteApiPlus;

    @Autowired
    private FollowupTcccRemoteApiPlus followupTcccRemoteApiPlus;

    @Value("#{${tccc.envPhoneMap}}")
    private Map<String, String> tcccEnvPhoneMap;

    @Value("${hospital.message.tccc.tag:SF@}")
    private String hospitalMessageTcccTag;


    public CallBackResponse callback(TcccCallBackRequest request) {
        log.info("invoke TcccRemotePlusService.callback() request:{}", request);
        CallBackResponse result;
        try {
            String action = request.getAction();

            // --- cdr：老逻辑（保持不变） ---
            if (TcccActionEnums.CDR.getCode().equals(action)) {
                String uui = request.getParams().getOrDefault("Uui", "").toString();
                if (uui.startsWith(hospitalMessageTcccTag)) {
                    request.getParams().put("Uui", uui.replaceAll(hospitalMessageTcccTag, ""));
                    result = followupTcccRemoteApiPlus.callback(request.getAction(), request.getParams());
                } else {
                    result = invokeTcccRemoteApi(request);
                }
                return result;
            }

            // --- record ---
            if (TcccActionEnums.RECORD.getCode().equals(action)) {
                String sessionId = String.valueOf(request.getParams().getOrDefault("SessionId", "")).trim();
                // 极端情况处理：SessionId 为空
                if (sessionId.isEmpty()) {
                    log.warn("sessionId为空，走invokeTcccRemoteApi逻辑 request:{}", request);
                    return invokeTcccRemoteApi(request);
                }
                // 分别查询健康与随访
                Result<CallDetailRecordVO> queryResult = tcccRemoteApiPlus.getBySessionId(sessionId);
                cn.strong.common.base.Result<FollowupCallAudioResponse> followResult = followupTcccRemoteApiPlus.getFollowBySessionId(sessionId);

                boolean healthExists = queryResult != null && queryResult.getData() != null;
                boolean followExists = followResult != null && followResult.getData() != null;

                // 情况1：两边都查不到 → 直接两个系统都写
                if (!healthExists && !followExists) {
                    return handleRecordBothEmpty(request, sessionId);
                }
                // 情况2：仅随访存在 → 随访逻辑
                if (!healthExists && followExists) {
                    log.info("RECORD分流：健康不存在，随访存在 → 走随访逻辑 sessionId:{}", sessionId);
                    return followupTcccRemoteApiPlus.callback(request.getAction(), request.getParams());
                }
                // 情况3：健康存在（无论随访是否存在）→ 健康逻辑
                log.info("RECORD分流：健康已存在 → 走健康逻辑 sessionId:{}", sessionId);
                return invokeTcccRemoteApi(request);
            }

            // --- 兜底（默认走 tcccRemoteApi） ---
            result = invokeTcccRemoteApi(request);
            return result;

        } catch (Exception e) {
            log.error("invoke TcccRemotePlusService.callback() an error occurred!", e);
            throw new BusinessException("系统异常");
        }
    }


    /** 两边都查不到时，同时写健康和随访 */
    private CallBackResponse handleRecordBothEmpty(TcccCallBackRequest request, String sessionId) {
        log.warn("RECORD先到，健康与随访都未查到 → 两边都写一份 sessionId:{}", sessionId);
        CallBackResponse healthResp = invokeTcccRemoteApi(request);
        CallBackResponse followResp = followupTcccRemoteApiPlus.callback(request.getAction(), request.getParams());
        return Optional.ofNullable(healthResp).orElse(Optional.ofNullable(followResp).orElse(new CallBackResponse()));
    }

    private CallBackResponse invokeTcccRemoteApi(TcccCallBackRequest request) {
        RouteCallbackRequest routeCallbackRequest = new RouteCallbackRequest();
        routeCallbackRequest.setRequest(request);
        routeCallbackRequest.setCallbackType(RouteConstant.CALLBACK_TYPE_TCCC_CDR);
        return tcccRemoteApi.callback(buildEnv(routeCallbackRequest, request.getParams()));
    }


    public RouteCallbackRequest buildEnv(RouteCallbackRequest routeCallbackRequest, Map<String, Object> params) {
        for (Map.Entry<String, String> entry : tcccEnvPhoneMap.entrySet()) {
            String callerPhone = params.getOrDefault("Caller", "-1").toString();
            if (entry.getValue().contains(callerPhone)) {
                routeCallbackRequest.setTargetEnv(entry.getKey());
            }
            break;
        }
        log.info("tccc——callback——buildEnv，routeCallbackRequest：{}", JSONUtil.toJsonStr(routeCallbackRequest));
        return routeCallbackRequest;
    }

}
