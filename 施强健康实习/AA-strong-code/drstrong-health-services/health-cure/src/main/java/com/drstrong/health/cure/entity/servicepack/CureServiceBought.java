package com.drstrong.health.cure.entity.servicepack;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 患者购买的服务包
 * @author xialiang
 * @Description
 * @date Created in 15:46 2021/9/8
 */
@Data
@Accessors(chain = true)
@TableName("cure_service_bought")
public class CureServiceBought {

    /**
     *服务状态 已购买
     */
    public static final Integer CURRENT_STATUS_BOUGHT = 1;
    /**
     * 服务状态 未购买
     */
    public static final Integer CURRENT_STATUS_NOT_BOUGHT = 0;

    /**
     * id
     */
    private Long id;
    /**
     *服务包id
     */
    private Long packId;
    /**
     * patientId
     */
    private Long patientId;
    /**
     * uc_patientId
     */
    private Long ucPatientId;
    /**
     *服务包价格
     */
    private Integer packPrice;
    /**
     *服务名称
     */
    private String serviceName;
    /**
     *服务id
     */
    private Long serviceId;
    /**
     * 剩余次数
     */
    private Integer numberOfTimesLeft;
    /**
     * 服务总次数 0标识本服务无次数限制
     */
    private Integer quantityOfService;
    /**
     * 当前状态：0 未购买 1 已购买
     */
    private Integer currentStatus;
    /**
     * 过期时间
     */
    private Date expiredDate;
    /**
     * 服务描述
     */
    private String description;
    /**
     * 服务类型
     */
    private Integer category;
    /**
     * 医院id
     */
    private Integer hospitalId;
    /**
     * 排序等级
     */
    private Integer sortLevel;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 修改人
     */
    private Long updateBy;
}

