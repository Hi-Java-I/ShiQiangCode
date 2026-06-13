package com.drstrong.health.im.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.drstrong.health.common.enums.MsgTypeEnum;
import com.drstrong.health.im.domain.vo.ChatRecordVO;
import com.drstrong.health.im.service.ChatReadRecordRecommendServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2025/8/27 14:40
 */
@Slf4j
@Service
public class ChatReadRecordRecommendServerImpl implements ChatReadRecordRecommendServer {
    /**
     * 处理历史消息中的处方过期字段
     *
     * @param chatRecordVOList
     * @author liuqiuyi
     * @date 2025/8/27 14:40
     */
    @Override
    public void buildMsgExpireStatusByMsgType(List<ChatRecordVO> chatRecordVOList) {
        if (CollUtil.isEmpty(chatRecordVOList)) {
            return;
        }
        chatRecordVOList.forEach(chatRecordVO -> {
            // 仅处理目标消息类型
            Integer msgType = chatRecordVO.getMsgType();
            if (ObjectUtil.notEqual(MsgTypeEnum.PRESCRIPTION_INSTANCE_WAIT_AUDIT.getBusinessType(), msgType) &&
                    ObjectUtil.notEqual(MsgTypeEnum.HEALTH_RECOMMEND.getBusinessType(), msgType)) {
                return;
            }
            if (chatRecordVO.getBodies().isEmpty()) {
                return;
            }
            // 处理 v2:customExts 中的过期状态
            Object originalValue = chatRecordVO.getBodies().get("v2:customExts");
            if (ObjectUtil.isNotNull(originalValue)) {
                JSONObject mutableExts = new JSONObject(originalValue);
                Object expireAtObj = mutableExts.get("expireAt");
                Boolean expireStatus = setExpireStatus(expireAtObj);
                if (ObjectUtil.isNotNull(expireStatus)) {
                    mutableExts.set("expireStatus", expireStatus ? 0 : 1);
                    chatRecordVO.getBodies().put("v2:customExts", mutableExts);
                }
            }
            // 处理 Bodies 中的过期状态
            Object expireAt = chatRecordVO.getBodies().get("expireAt");
            Boolean expireStatus = setExpireStatus(expireAt);
            if (ObjectUtil.isNotNull(expireStatus)) {
                chatRecordVO.getBodies().put("expireStatus", expireStatus ? 0 : 1);
            }
        });
    }

    /**
     * 计算并设置过期状态（expireStatus）
     * 0：未过期，1：已过期
     */
    private Boolean setExpireStatus(Object expireAtObj) {
        if (ObjectUtil.isNull(expireAtObj)) {
            return null;
        }
        String expireAt = String.valueOf(expireAtObj).trim();
        if (StrUtil.isBlank(expireAt)) {
            return null;
        }
        try {
            // 解析时间并比较（支持多种常见格式）
            Date expireDate = DateUtil.parse(expireAt);
            return expireDate.after(new Date());
        } catch (Exception e) {
            log.error("解析消息体中的过期时间异常，参数为:{}", expireAt, e);
            return null;
        }
    }
}
