package com.naiterui.ehp.bs.recommend.dto;

import lombok.Data;

/**
 * @author lx
 * @date 2022/11/3 17:47
 */
@Data
public class MedicationRequireInfoDTO {

    /**
     * 处方id
     */
    private Long recommendId;

    /**
     * 原处方编号(老数据为处方编号，新数据为处方父编号)
     */
    private String parentInstanceSn;

    /**
     * 是否已申请求药(0，否；1，是)
     */
    private Integer require;

    /**
     * 续方申请状态：0：默认，1 :已续方，2：暂停用药， 3：失效
     */
    private Integer applyStatus;

    /**
     * 求药按钮文案
     */
    private String requireButton;

    /**
     * 续方失败原因
     */
    private String failReason;
}
