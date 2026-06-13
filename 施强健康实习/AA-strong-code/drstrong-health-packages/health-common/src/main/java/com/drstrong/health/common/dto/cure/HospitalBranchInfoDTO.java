package com.drstrong.health.common.dto.cure;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/21 14:51
 */
@Data
public class HospitalBranchInfoDTO implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     *  主键id
     */
    private Long id;

    /**
     *  医院id(dr_hospital表id)
     */
    private Long hospitalId;
    private List<Long> hospitalIds;

    /**
     *  医院名称
     */
    private String hospitalName;

    /**
     *  分院名称
     */
    private String subBranchName;

    /**
     *  分院id
     */
    private String subBranchId;

    /**
     *  0 启用 1禁用
     */
    private Integer whetherEnable;

}
