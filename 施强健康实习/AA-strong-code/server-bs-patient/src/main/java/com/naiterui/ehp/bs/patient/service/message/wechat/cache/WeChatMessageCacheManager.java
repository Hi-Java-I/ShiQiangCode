package com.naiterui.ehp.bs.patient.service.message.wechat.cache;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.mq.wechat.WechatTextMessage;
import com.google.common.collect.Lists;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.patient.enums.WechatTextMessageTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/7/22 15:18
 */
@Component
@Slf4j
public class WeChatMessageCacheManager {
    private static final String IMPROVE_INFORMATION_TEXT_MSG_LIMIT = "PATIENT:WECHAT:MESSAGE:INFORMATION:LIMIT:%s:%s";

    private static final String INFORMATION_RESERVE_MSG = "PATIENT:WECHAT:MESSAGE:INFORMATION:RESERVE:%s";

    private static final String HEALTH_INFO_RESERVE_MSG = "PATIENT:WECHAT:MESSAGE:HEALTHINFO:RESERVE:%s";

    public void setImproveInformation(String openId, WechatTextMessage wechatCustomMessage) {
        RedisUtil.valueOps().set(generateImproveInformationKey(openId), JSON.toJSONString(wechatCustomMessage), 86400 * 2);
    }

    public WechatTextMessage getImproveInformation(String openId) {

        try {
            String value = RedisUtil.valueOps().getString(generateImproveInformationKey(openId));
            if (CharSequenceUtil.isNotEmpty(value)) {
                return JSON.parseObject(value, WechatTextMessage.class);
            }
        } catch (Exception e) {
            log.error("获取完善信息失败", e);
        }
        return null;
    }

    public List<WechatTextMessage> getAll(String date, Integer msgType) {
        String key = generateReserveMsgKey(date, msgType);
        List<WechatTextMessage> result = Lists.newArrayList();
        try {
            List<String> redisValue = RedisUtil.listOps().lrange(key, 0, -1);

            redisValue.forEach(x -> result.add(JSON.parseObject(x, WechatTextMessage.class)));
        } catch (Exception e) {
            log.error("序列化留存消息失败", e);
        }
        return result;
    }

    public void lPushReserveMsg(WechatTextMessage wechatTextMessage, Integer msgType) {
        String key = generateReserveMsgKey(msgType);
        RedisUtil.listOps().lpush(key, JSON.toJSONString(wechatTextMessage));
    }

    public void delReserveMsg(String date, Integer msgType) {
        RedisUtil.keyOps().delete(generateReserveMsgKey(date, msgType));
    }

    public WechatTextMessage rPopReserveMsg(String date, Integer msgType) {
        try {
            String key = generateReserveMsgKey(date, msgType);
            String value = RedisUtil.listOps().rpop(key);
            if (CharSequenceUtil.isNotEmpty(value)) {
                return JSON.parseObject(value, WechatTextMessage.class);
            }
        } catch (Exception e) {
            log.error("获取留存完善信息失败", e);
        }
        return null;
    }

    public boolean existImproveInformation(String openId) {
        return CharSequenceUtil.isNotEmpty( RedisUtil.valueOps().getString(generateImproveInformationKey(openId)));
    }

    public String generateImproveInformationKey(String openId) {
        return String.format(IMPROVE_INFORMATION_TEXT_MSG_LIMIT, openId, DateUtil.format(DateUtil.date(), "yyyy-MM-dd"));
    }

    public String generateReserveMsgKey(Integer msgType) {
        return generateReserveMsgKey(CharSequenceUtil.EMPTY, msgType);
    }

    public String generateReserveMsgKey(String date, Integer msgType) {
        String content = getReserveKey(msgType);
        return CharSequenceUtil.isEmpty(date) ? String.format(content, DateUtil.format(DateUtil.date(), "yyyy-MM-dd")) : String.format(content, date);
    }


    public String getReserveKey(Integer msgType) {
        if (WechatTextMessageTypeEnum.isImproveInformation(msgType)) {
            return INFORMATION_RESERVE_MSG;
        } else if (WechatTextMessageTypeEnum.isPreHealthInfo(msgType)) {
            return HEALTH_INFO_RESERVE_MSG;
        } else {
            return CharSequenceUtil.EMPTY;
        }
    }
}
