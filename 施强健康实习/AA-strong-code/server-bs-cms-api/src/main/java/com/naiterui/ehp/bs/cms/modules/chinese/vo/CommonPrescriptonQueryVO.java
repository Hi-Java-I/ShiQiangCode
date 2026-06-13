package com.naiterui.ehp.bs.cms.modules.chinese.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CommonPrescriptonQueryVO {

    /**
     * 常用方类型：0 中医  1 西医常用方
     */
    private Integer prescriptonType;

    /**
     * 常用方ID
     */
    private Long id;

    /**
     * 医生ID
     */

    private Long doctorId;

    /**
     * 诊断名
     */
    private String diagnoses;

    /**
     * 当前页码
     */
    private Integer pageNo;

    /**
     * 每页条数
     */
    private Integer pageSize;



    @ApiModelProperty(value = "1 新建 2 推荐处方")
    private Integer type;


    @ApiModelProperty(value = "推荐方Id")
    private Long prescriptonId;
}
