package com.drstrong.health.order.model.old;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author guoyongxiang
 * @date 2019-05-14 18:02
 * @since 1.0.0
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class OldCartItem implements Serializable {

    private static final long serialVersionUID = 7443072759664731645L;

    public static final Integer WEST_TYPE = 1;
    public static final Integer CHINESE_TYPE = 2;
    public static final Integer HEALTH_TYPE = 3;

    private Long id;
    /**
     * 用户id
     */
    private Long userId;
    /**
     * 商品ID
     */
    private Long productId;
    /**
     * skuId
     */
    private Long skuId;
    /**
     * 商品数量
     */
    private Integer quantity;
    /**
     * 处方ID(自选非处方为0)
     */
    private Long recomId;
    /**
     * 是否处方药
     */
    private Integer rx;
    /**
     * 勾选状态(0:未选中, 1:选中)
     */
    private Integer selected;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 处方类型：1-西药 2-中药 3-辅助方
     */
    private Integer recomType;

    /**
     * 购买状态：0-未购 1-已购 -1-删除
     */
    private Integer buyStatus;

    /**
     * 医生id
     */
    private Long doctorId;


    /**
     * 库房 id
     */
    private Long warehouseId;

    /**
     * 三方药房id
     */
    private Long pharmacyId;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 用户中心的患者用户id
     */
    private Long ucPatientId;

    /**
     * 用户中心的医生用户id
     */
    private Long ucDoctorId;
}
