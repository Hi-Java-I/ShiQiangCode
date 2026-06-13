package com.drstrong.health.third.party.model.generic.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/4/16 9:51
 * @ClassName: GenericBacklogRequest
 * @Description : 通用待办请求类
 */
@Data
@ApiModel("通用待办请求类")
public class GenericBacklogRequest {

    /**
     * @see com.drstrong.health.common.enums.BacklogTypeEnum
     */
    @ApiModelProperty(value = "待办类型——BacklogTypeEnum")
    private Integer backlogType;

    /**
     * @see com.drstrong.health.common.enums.BacklogBusinessTypeEnum
     */
    @ApiModelProperty(value = "业务类型——BacklogBusinessTypeEnum")
    private Integer backlogBusinessType;

    @ApiModelProperty(value = "关联的业务ID")
    private String businessId;

    /**
     * @see com.drstrong.health.common.enums.BacklogOperationEnum
     */
    @ApiModelProperty(value = "操作类型——BacklogOperationEnum")
    private Integer backlogOperation;

    @ApiModelProperty(value = "待办标题，最长长度50字符")
    private String backlogTitle;

    @ApiModelProperty(value = "待办子标题，最长长度50字符")
    private String backlogSubTitle;

    @ApiModelProperty(value = "待办内容，最大长度255字符")
    private String backlogContent;

    @ApiModelProperty(value = "跳转链接")
    private String backlogUrl;

    @ApiModelProperty(value = "过期时间，示例：2025-10-31 23:59:59")
    private String expiredTime;

    @ApiModelProperty(value = "备注")
    private String remark;
}
