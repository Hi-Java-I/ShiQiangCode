package com.drstrong.health.cure.entity.servicepack;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.Date;

/**
 * 服务使用记录表
 * @author xialiang
 * @Description
 * @date Created in 17:20 2021/9/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CureServiceUsageRecord {
    /**
     * id
     */
    private Long id;
    /**
     *患者id
     */
    private Long patientId;
    /**
     *患者用户中心id
     */
    private Long ucPatientId;
    /**
     *服务id
     */
    private Long serviceId;
    /**
     *服务包id
     */
    private Long packId;

    public static final Integer SERVICE_TYPE_CURE_CONSULT = 0;

    public static final Integer SERVICE_TYPE_CURE_RESERVE = 1;
    /**
     *服务类型  0 问诊服务  1 预约服务
     */
    private Integer serviceType;
    /**
     *业务id  问诊id、预约id等 主要给后台业务使用
     */
    private Long businessId;
    /**
     * 已购服务id
     */
    private Long serviceBoughtId;
    /**
     * 创建时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 修改时间
     */
    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改人
     */
    private Long changedBy;

}
