package com.drstrong.health.common.vo.workBench;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("医生行为数据")
public class BehavioralDataVO {

    @ApiModelProperty("绑定数据类型0:无绑定数据，1:绑定数据")
    private Integer bindDataType;

    @ApiModelProperty("bd用户姓名")
    private String bdName;

    @ApiModelProperty("医生端五项数据")
    private DoctorClientFiveItemDataVO doctorClientFiveItemData;

    @ApiModelProperty("问诊数据")
    private ConsultationDataVO consultationData;

    @ApiModelProperty("治疗方案数据")
    private TreatmentPlanDataVO treatmentPlanData;

}
