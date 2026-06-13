package com.drstrong.health.cure.entity.servicepack;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 服务包entity
 * @author xialiang
 * @Description
 * @date Created in 10:10 2021/9/7
 */
@Data
@Accessors(chain = true)
@TableName("cure_service_pack")
public class CureServicePack {
    /**
     * 服务包id
     */
    private Long id;
    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者用户中心id
     */
    private Long ucPatientId;
    /**
     * 服务包名称
     */
    private String name;
    /**
     *服务包价格
     */
    private Integer price;
    /**
     * 服务包有效期
     */
    private Integer validPeriod;
    /**
     * 医院id
     */
    private Integer hospitalId;
    /**
     * 医院名称
     */
    private String hospitalName;
    /**
     *服务包描述
     */
    private String description;
}
