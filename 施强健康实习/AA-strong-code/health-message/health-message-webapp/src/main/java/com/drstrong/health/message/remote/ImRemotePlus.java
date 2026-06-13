package com.drstrong.health.message.remote;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.vo.im.ImMsgRecordVO;
import com.drstrong.health.imapi.api.ImChatRecordApi;
import com.drstrong.health.imapi.api.ImGroupCommonApi;
import com.drstrong.health.imapi.domain.dto.ImMsgAiDTO;
import com.drstrong.health.imapi.domain.vo.GroupBaseInfoVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/12/25
 */
@Slf4j
@Component
public class ImRemotePlus {

    @Resource
    private ImChatRecordApi imChatRecordApi;

    @Resource
    private ImGroupCommonApi imGroupCommonApi;

    public void updateMsgAiByMsgId(ImMsgAiDTO imMsgAiDTO) {
        log.info("调用IM服务修改im消息ai展示标识参数,param:{}", JSONUtil.toJsonStr(imMsgAiDTO));
        try {
            CommonResponse<Void> response = imChatRecordApi.updateMsgAiByMsgId(imMsgAiDTO);
            if (null == response || !response.isSuccess()) {
                log.error("[IM服务调用异常:ImChatRecordApi-updateMsgAiByMsgId] imMsgAiDTO:{}", JSONUtil.toJsonStr(imMsgAiDTO));
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:ImChatRecordApi-updateMsgAiByMsgId]", e);
        }
    }

    public GroupBaseInfoVO getGroupBaseInfoByGroupId(String groupId) {
        log.info("调用IM服务查询群组信息参数,groupId:{}", groupId);
        try {
            return imGroupCommonApi.getGroupBaseInfoByGroupId(groupId);
        } catch (Exception e) {
            log.error("[IM服务调用异常:ImChatRecordApi-updateMsgAiByMsgId]", e);
        }
        return null;
    }

    public List<ImMsgRecordVO> getChatRecordsByMsgIds(List<Long> msgIds) {
        log.info("批量获取im消息,msgIds:{}", msgIds);
        try {
            CommonResponse<List<ImMsgRecordVO>> response = imChatRecordApi.getChatRecordsByMsgIds(msgIds);
            if (response.isSuccess()) {
                return response.getData();
            } else {
                log.error("[IM服务调用异常:imChatRecordApi-getChatRecordsByMsgIds] msgIds:{},  result:{}", msgIds, response.getMsg());
                throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
            }
        } catch (Exception e) {
            log.error("[IM服务调用异常:imChatRecordApi-getChatRecordsByMsgIds]", e);
            throw new BusinessException(e.getMessage());
        }
    }
}
