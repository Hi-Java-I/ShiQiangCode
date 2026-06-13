package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/17
 */
@Data
@ApiModel(value = "QueryDoctorLabelHistoryRequest", description = "系统标签/自定义标签更新记录查询参数")
public class QueryDoctorLabelHistoryRequest extends LabelBaseRequest {

    @ApiModelProperty(value = "当前页码", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

}
