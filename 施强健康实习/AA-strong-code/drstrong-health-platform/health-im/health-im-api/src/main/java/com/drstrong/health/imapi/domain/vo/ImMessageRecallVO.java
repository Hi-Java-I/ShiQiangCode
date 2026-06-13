package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/9/30 9:19
 * @ClassName: ImMessageRecallVO
 * @Description : IM撤回配置VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImMessageRecallVO {

    /**
     * @see com.drstrong.health.common.enums.AccountTypeEnum
     */
    @ApiModelProperty("端ID，1-患者，2-医生，3-BD，4-医生助手")
    private Integer serverType;

    @ApiModelProperty("是否可以撤回，0-不能撤回，1-可以撤回（所有消息内容，包括卡片）")
    private Integer messageRecallSwitch;

    @ApiModelProperty("撤回时间（ms）")
    private Integer messageRecallTime;
}
