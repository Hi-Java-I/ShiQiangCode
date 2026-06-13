package com.drstrong.health.third.party.model.digitalmarketing.healthtask.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @Author Zan
 * @Create 2025/3/25 11:09
 * @ClassName: ReviewUserStatusRequest
 * @Description : 审核用户状态请求类
 */
@Data
@ApiModel("审核用户状态请求类")
public class ReviewUserStatusRequest {

    @ApiModelProperty(value = "待办用户手机号码，示例：13000000001")
    @NotEmpty(message = "ownerPhone不能为空")
    private String ownerPhone;

    /**
     * @see com.drstrong.health.third.party.enums.ThirdPartyRegisterExamineEnum
     */
    @ApiModelProperty(value = "注册/审核用户状态，1注册成功，审核通过；2注册成功，待审核；3注册成功，审核失败；4注册失败，不进入审核流程")
    @NotNull(message = "ownerStatus不能为空")
    private Integer ownerStatus;

    @ApiModelProperty(value = "备注（可填失败原因）")
    private String ownerRemarks;
}
