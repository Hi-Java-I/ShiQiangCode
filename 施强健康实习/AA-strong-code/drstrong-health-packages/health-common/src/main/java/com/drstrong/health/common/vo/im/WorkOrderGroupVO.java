package com.drstrong.health.common.vo.im;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2024/11/14 9:30
 * @ClassName: WorkOrderGroupVO
 * @Description : 工单群组VO类（存储三大群聊ID）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class WorkOrderGroupVO {

    @ApiModelProperty("医患群组id(问诊会话、三方群)")
    private String doctorPatientGroupId;

    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;

    @ApiModelProperty("医生私聊群组id")
    private String assistantDoctorGroupId;
}
