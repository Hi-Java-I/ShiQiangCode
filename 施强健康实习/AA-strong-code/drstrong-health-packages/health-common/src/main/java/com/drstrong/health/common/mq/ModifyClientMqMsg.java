package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.Set;

/**
 * @Author andy
 * @CDate 2024/11/29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModifyClientMqMsg extends BaseMessage {

    @ApiModelProperty(value = "换绑后员工茴茴编号")
    private Long newRepresentId;
    @ApiModelProperty(value = "换绑前员工茴茴编号")
    private Long oldRepresentId;
    @ApiModelProperty(value = "换绑后员工ERP编号")
    private String newRepresentErpId;

    @ApiModelProperty(value = "换绑后员工ERP编号")
    private String oldRepresentErpId;

    @ApiModelProperty(value = "客户茴茴编号")
    private Set<Long> clientIdList;

    @ApiModelProperty(value = "有无绑定 有-Y，无-N")
    private String bindCheck;

    private Long ucUserId;
    private String serialNumber;
}