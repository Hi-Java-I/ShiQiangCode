package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 活动处方关联表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
public class ActivityPresRelation extends NewBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 处方id
     */
    private Long prescriptionId;

    /**
     * 处方笺编号
     */
    private String serialNumber;

    /**
     * 处方类型(0:线上处方，1:线下处方)
     */
    private Integer prescriptionType;

    /**
     * 活动模板id
     */
    private Long activityTemplateId;

    /**
     * 是否临观(0:否，1:是)
     */
    private Integer activityFlag;

    /**
     * 医助是否修改活动标识(0:否，1:是)
     */
    private Integer daModifyFlag;

}
