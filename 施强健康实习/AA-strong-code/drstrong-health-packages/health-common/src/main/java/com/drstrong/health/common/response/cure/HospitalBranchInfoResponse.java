package com.drstrong.health.common.response.cure;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @Author: zsy
 * @Date: 2024/12/21 14:53
 */
@Data
public class HospitalBranchInfoResponse implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     *  主键id
     */
    @ApiModelProperty("主键id")
    private Long id;

    /**
     *  医院id(dr_hospital表id)
     */
    @ApiModelProperty("医院id(dr_hospital表id)")
    private Long hospitalId;

    /**
     *  医院名称
     */
    @ApiModelProperty("医院名称")
    private String hospitalName;

    /**
     *  分院名称
     */
    @ApiModelProperty("分院名称")
    private String subBranchName;

    /**
     *  分院id
     */
    @ApiModelProperty("分院id")
    private String subBranchId;

    /**
     *  0 启用 1禁用
     */
    @ApiModelProperty("0 启用 1禁用")
    private Integer whetherEnable;

    /**
     *  医院具体实现类编码,预约挂号根据此编码获取实现类进行查询
     */
    @ApiModelProperty("医院具体实现类编码,预约挂号根据此编码获取实现类进行查询")
    private String strategyTypeCode;

    /**
     * 医生信息同步url
     */
    @ApiModelProperty("医生信息同步url")
    private String doctorInfoSyncUrl;
}
