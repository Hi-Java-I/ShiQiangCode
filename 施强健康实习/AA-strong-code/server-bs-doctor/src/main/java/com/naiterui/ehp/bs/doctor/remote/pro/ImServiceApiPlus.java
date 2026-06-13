package com.naiterui.ehp.bs.doctor.remote.pro;


import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.vo.MsgVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Map;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/05/20
 */
@Component
@Slf4j
public class ImServiceApiPlus {

    @Resource
    private ImServiceApi imServiceApi;


    public MsgVO sendCustomMessageToGroupByAdmin(String groupId, String content) {
        if (ObjectUtil.hasNull(groupId, content)) {
            log.error("管理员身份向群组发送文本消息参数为空");
            return null;
        }
        log.info("以管理员身份给群组发送自定义消息参数groupId:{}, msgType:{}, content:{}", groupId, content);
        CommonResponse<MsgVO> response = null;
        try {
            response = imServiceApi.sendTextMessageToGroupWithGroupIdByAdmin(groupId, content);
        } catch (Exception e) {
            log.error("以管理员身份向群组发送文本消息异常groupId：{}", groupId, e);
        }
        if (response.isSuccess()) {
            return response.getData();
        }
        log.error("管理员身份向群组发送文本消息异常groupId：{}, response:{}", groupId, response);
        return null;
    }

    public MsgVO sendCustomMsgToGroupByAdmin(String groupId,String msgType, Map<String, Object> content) {
        if (ObjectUtil.hasNull(groupId, content)) {
            log.error("管理员身份向群组发送消息参数为空");
            return null;
        }
        log.info("以管理员身份给群组发送自定义消息参数groupId:{}, msgType:{}, content:{}", groupId,msgType, content);
        CommonResponse<MsgVO> response = null;
        try {
            response = imServiceApi.sendCustomMessageToGroupByAdmin(groupId,msgType, content);
        } catch (Exception e) {
            log.error("以管理员身份向群组发送文本消息异常groupId：{}", groupId, e);
        }
        if (response.isSuccess()) {
            return response.getData();
        }
        log.error("管理员身份向群组发送文本消息异常groupId：{}, response:{}", groupId, response);
        return null;
    }
}
