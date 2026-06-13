package com.naiterui.ehp.bs.patient.dto.statistics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lx
 * @date 2022/11/5 10:10
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientClientStatisticsRequest {

    /**
     * 事件类型:100收到离线模板消息，1001点击模板消息，1002点击IM消息，1003发送IM消息，
     *         200收到处方模板消息，2001点击查看处方详情，2002点击购买，2003点击结算，2004点击支付
     */
    private String eventType;

    /**
     * 用户id
     */
    private Long ucUserId;

    /**
     * 用户类型：1患者、2医生、3销售、4医助
     */
    private Integer userType;

    /**
     * 环境：生产环境prod，测试环境test
     * 云函数暂时没有测试环境，使用此字段区分测试环境还是生产环境，不同环境统计信息存储在不同的表中
     */
    private String env;
}
