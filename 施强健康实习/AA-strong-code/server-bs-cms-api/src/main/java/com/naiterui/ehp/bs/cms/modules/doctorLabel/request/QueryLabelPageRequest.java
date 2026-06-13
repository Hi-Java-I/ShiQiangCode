package com.naiterui.ehp.bs.cms.modules.doctorLabel.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/1/12
 */
@Data
@ApiModel(value = "QueryLabelPageRequest", description = "系统标签/自定义标签分页查询参数")
public class QueryLabelPageRequest {

    @ApiModelProperty(value = "标签名", required = true)
    private String labelName;

    @ApiModelProperty(value = "标签类型：0-系统标签，1-自定义标签", required = true)
    private Integer labelType;

    @ApiModelProperty(value = "开始时间", required = true)
    private String startDate;

    @ApiModelProperty(value = "结束时间", required = true)
    private String endDate;

    @ApiModelProperty(value = "当前页码", required = true)
    private Integer pageNo;

    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

}
