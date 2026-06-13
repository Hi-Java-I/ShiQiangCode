package com.drstrong.health.order.utils;

import com.drstrong.health.order.constants.enums.OrderTypeEnum;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

import static com.drstrong.health.order.constants.constant.OrderConstant.SEQ_MAX_LEN;
import static com.drstrong.health.order.constants.constant.OrderConstant.USER_ID_LAST_CUT_LEN;

/**
 * @ClassName: OrderSnUtil
 * @Author:fant
 * @Description: 订单编号生成工具类
 * @Date:Create in 15:54 2021/12/16
 * @version: v1.0
 */
@Slf4j
@Service
public class OrderSnHelper {


    @Resource
    private RedisUtils redisUtils;

    /**
     * 订单类型（2位）+日期+userId后4位+自增编号
     *
     * @return
     */
    public String getOrderSn(OrderTypeEnum orderTypeEnum, Long userId) {
        StringBuilder orderSn = new StringBuilder();
        // 时间戳(8位)
        LocalDateTime now = LocalDateTime.now();
        String dateTimeString = LocalDateUtil.formatLocalDate(now, LocalDateUtil.yyyyMMddHHmmss);
        orderSn.append(String.format("%02d", orderTypeEnum.getCode()));
        orderSn.append(dateTimeString);
        String dateString = LocalDateUtil.formatLocalDate(now, LocalDateUtil.yyyyMMdd_DF);
        // 订单类型(2位)
        long incrment = redisUtils.incr(RedisKeyUtils.getUnReflectKey(dateString), 1);
        redisUtils.expire(RedisKeyUtils.getUnReflectKey(dateString), RedisKeyUtils.ORDER_SN_EXPIRE);
        String userIdLastFour = String.format("%04d", userId);
        if (userIdLastFour.length() > USER_ID_LAST_CUT_LEN) {
            userIdLastFour = userIdLastFour.substring(userIdLastFour.length() - USER_ID_LAST_CUT_LEN);
        }
        orderSn.append(userIdLastFour);

        String sequenceNumber = String.format("%03d", incrment);
        if (sequenceNumber.length() > SEQ_MAX_LEN) {
            sequenceNumber = sequenceNumber.substring(sequenceNumber.length() - SEQ_MAX_LEN);
        }
        orderSn.append(sequenceNumber);

        log.debug("生成新的订单号，订单号类型:{} 订单号:{}", orderTypeEnum, orderSn);
        return orderSn.toString();
    }

}
