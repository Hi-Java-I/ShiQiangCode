package com.drstrong.health.order.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * 订单暂停推送的配置项
 *
 * @author liuqiuyi
 * @date 2023/8/4 11:27
 */
@Data
@Configuration
public class OrderPausePushConfig {
    /**
     * 中药订单暂停推送标志
     */
    @Value("${chinese.order.pause.push.flag:false}")
    private Boolean chineseOrderPausePushFlag;

    /**
     * 提交中药订单到三方系统，需要查询的订单子状态
     * <p> 配置示例：confirm.chinese.orderSubStatus=1,2,3,4,5  </>
     * <p> 这里使用了 SpEL 表达式，会按照,分割  </>
     */
    @Value("#{'${confirm.chinese.orderSubStatus:26}'.split(',')}")
    private List<Integer> confirmChineseOrderSubStatusList;

    /**
     * 订单推送失败暂停时间
     */
    @Value("${order.send.failed.pause.time:30}")
    private Integer orderSendFailedPauseTime;
}
