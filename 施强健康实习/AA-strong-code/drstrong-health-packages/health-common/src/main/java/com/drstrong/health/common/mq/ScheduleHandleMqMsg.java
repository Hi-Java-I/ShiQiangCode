package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;


/**
 * @author zzw
 * @since 2022/11/30
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScheduleHandleMqMsg extends BaseMessage {

    @ApiModelProperty(value = "操作类型：0:解绑、1:换绑、2:新增绑定")
    private Integer operationType;

    @ApiModelProperty(value = "医生id")
    private Set<Long> clientIdList;

    @ApiModelProperty(value = "换绑后员工茴茴编号")
    private Long newRepresentId;

    @ApiModelProperty(value = "换绑后员工ERP编号")
    private String newRepresentErpId;

    @ApiModelProperty(value = "换绑前员工茴茴编号")
    private Long oldRepresentId;
}
