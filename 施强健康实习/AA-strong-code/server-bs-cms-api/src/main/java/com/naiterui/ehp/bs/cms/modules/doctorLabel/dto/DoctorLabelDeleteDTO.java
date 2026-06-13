package com.naiterui.ehp.bs.cms.modules.doctorLabel.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author liping
 * @since 2022/1/14
 */
@Data
public class DoctorLabelDeleteDTO {

    @ApiModelProperty(value = "标签id")
    private String labelId;

    @ApiModelProperty(value = "医生id集合")
    private List<Long> doctorIdList;

    @ApiModelProperty(value = "操作：1-新增，2-修改，3-删除")
    private Integer operation;

    @ApiModelProperty(value = "操作时间")
    private Date operatedAt;

    @ApiModelProperty(value = "操作人茴茴id")
    private String operatedById;

    @ApiModelProperty(value = "操作人姓名")
    private String operatedByName;

}
