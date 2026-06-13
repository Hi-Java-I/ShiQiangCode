package com.drstrong.health.assistant.model.response;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ProcessingWorkOrderGroupInfoVO extends OperateWorkOrderReturnVO implements Serializable {

    /**
     * 群组基本信息
     */
    @ApiModelProperty("群组基本信息")
    private GroupInfoVO groupInfo;

    /**
     * 当前工单
     */
    @ApiModelProperty("当前工单")
    private List<GroupWorkOrderVO> dealWorkOrderList;

    /**
     * 其他工单
     */
    @ApiModelProperty("其他工单")
    private List<GroupWorkOrderVO> groupWorkOrderList;



    /**
     * 私聊群组id
     */
    @ApiModelProperty("患者私聊群组id")
    private String assistantPatientGroupId;

    /**
     * 医患群组id
     */
    @ApiModelProperty("医患群组id")
    private String doctorPatientGroupId;

    /**
     * 医生私聊群id
     */
    @ApiModelProperty("医生私聊群组id")
    private String doctorDaGroupId;

    @ApiModelProperty("导诊群聊ID")
    private String medicalGuideGroupId;

}
