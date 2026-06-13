package com.naiterui.ehp.bs.emr.remote.plus;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Objects;

@Component
@Slf4j
public class ImServicePlus {

    @Resource
    private ImServiceApi imServiceApi;

    public MsgVO sendCustomMessageToGroupWithGroupIdByAIAssistant(String from, String groupId, String msgType, Map<String, Object> content) {
        log.info("invoke ImServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant from:{}, groupId:{},msgType:{},content:{}", from, groupId, msgType, content);
        try {
            CommonResponse<MsgVO> msgVOCommonResponse = imServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant(from, groupId, msgType, content);
            if (Objects.isNull(msgVOCommonResponse) || !msgVOCommonResponse.isSuccess()) {
                throw new BusinessException("invoke ImServiceApi.sendCustomMessageToGroupWithGroupIdByAIAssistant error");
            } else {
                return msgVOCommonResponse.getData();
            }
        } catch (Exception e) {
            log.error("invoke ImChatRecordApi.sendCustomMessageToGroupWithGroupIdByAIAssistant error, e:", e);
        }
        return null;
    }
}
