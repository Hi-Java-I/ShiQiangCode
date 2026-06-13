package com.drstrong.health.common.request.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

@Accessors(chain = true)
@Data
public class ImSearchCommonRequest {

    @ApiModelProperty("群组ID")
    private String imGroupId;

    @ApiModelProperty("页数")
    @NotNull(message = "pageNum 不能为空")
    @Min(value = 1, message = "pageNum 不能小于1")
    private Integer pageNum = 1;

    @ApiModelProperty("当前页条数")
    @NotNull(message = "pageSize 不能为空")
    @Min(value = 1, message = "pageSize 不能小于1")
    private Integer pageSize = 10;

    @ApiModelProperty("搜索字段")
//    @NotEmpty(message = "搜索字段不能为空")
    private String searchKey;

    @ApiModelProperty("搜索时间范围 0-搜索全部 1-近三个月 2-近半年  3-近一年")
    @NotNull(message = "搜索时间范围不能为空 ")
    @Min(value = 0, message = "searchTimeRange 不能小于0")
    @Max(value = 3, message = "searchTimeRange 不能大于3")
    private Integer searchTimeRange;

    @ApiModelProperty("前端不传该参数  后端根据searchTimeRange 处理成对应的搜索时间范围")
    private Long searchTimeBegin;

    @ApiModelProperty("前端不传该参数  后端根据searchTimeRange 处理成对应的搜索时间范围")
    private Long searchTimeEnd;

    @ApiModelProperty("用户中心id 前端不传该参数")
    private Long userId;

    @ApiModelProperty("用户角色 前端不传该参数")
    private Integer role;

}


