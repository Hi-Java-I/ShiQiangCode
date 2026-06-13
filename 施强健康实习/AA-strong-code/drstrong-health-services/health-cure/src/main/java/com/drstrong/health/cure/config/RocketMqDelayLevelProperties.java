package com.drstrong.health.cure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

/**
 * mq延时级别
 */
@Data
@Component
@ConfigurationProperties(prefix = "mq.delay-level")
@PropertySource(value = "classpath:config/${spring.profiles.active}/mq-delay-level.properties", encoding = "UTF-8")
public class RocketMqDelayLevelProperties {
    /**
     * 问诊24小时自动关闭
     */
    private Integer consultAutoFinished;

    /**
     * 患者超1小时未支付问诊订单
     */
    private Integer patientNotPay1h;
    /**
     * 患者超24小时未支付问诊订单
     */
    private Integer patientNotPay24h;

    /**
     * 医生1小时未接诊（2022.4.27 医助2.1项目变更时间为15分钟）
     */
    private Integer doctorNotAccept1h;
    /**
     * 医生47小时未接诊【47小时对应秒数】
     */
    private Long doctorNotAccept47h;
    /**
     * 医生48小时未接诊【48小时对应秒数】
     */
    private Long doctorNotAccept48h;
    /**
     * 问诊开始后，医生1小时未响应患者
     */
    private Integer doctorNotReply1h;
    /**
     * 问诊开始后，医生1小时未开方da
     */
    private Integer doctorNotkaifang1h;

    /**
     * 医生15分钟未接诊 也未拒诊 -  由原来1小时改为15分钟
     */
    private Long doctorNotReplay;

    /**
     * 患者24小时未评价问诊
     */
    private Integer patientNotEvaluateConsult;

    /**
     * 预约记录生成时间2小时  测试环境1分钟
     */
    private Integer reserveNotContacted;

}
