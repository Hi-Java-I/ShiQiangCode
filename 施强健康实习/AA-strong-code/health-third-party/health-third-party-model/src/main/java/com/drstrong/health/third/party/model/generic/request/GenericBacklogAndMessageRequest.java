package com.drstrong.health.third.party.model.generic.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/4/16 9:40
 * @ClassName: GenericBacklogAndMessageRequest
 * @Description :  通用待办/消息请求类（目前服务于乐课网）
 */
@Data
@ApiModel("通用待办/消息请求类")
public class GenericBacklogAndMessageRequest {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("业务类型，1待办，2消息")
    private Integer businessType;

    @ApiModelProperty("通用待办请求类")
    private GenericBacklogRequest genericBacklogRequest;

    @ApiModelProperty("通用消息请求类")
    private GenericMessageRequest genericMessageRequest;
}
