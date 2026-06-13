package com.naiterui.ehp.bs.recommend.bean;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 处方相关文件表
 * </p>
 *
 * @author xushaohua
 * @since 2022-03-22
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PrescriptionFile extends NewBaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 业务Id
     */
    private Long businessId;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 业务类型 1 线下处方图片 0 线上处方图片
     */
    private Integer businessType;

    /**
     * 备注
     */
    private String remark;

}
