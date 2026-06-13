package com.naiterui.ehp.bs.cms.modules.doctorLabel.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/12
 */
@ApiModel(value = "标签更新记录VO")
@Data
public class LabelRecordVO {

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("更新时间")
    private String updateAt;

    @ApiModelProperty("操作人")
    private String operateBy;

    @ApiModelProperty("操作id：0 新增，1 删除")
    private Integer operation;

    @ApiModelProperty("操作")
    private String operationName;

}
