package com.drstrong.health.user.vo.patient;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhangzhenwu
 * @description 患者活动信息VO
 * @createDate 2025/03/15
 */
@Data
public class PatientActivityInfoVO {

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者uc id")
    private Long ucPatientId;

    @ApiModelProperty("显示找医生入口")
    private Boolean showFindDoctor;

    @ApiModelProperty("参与项目")
    private List<ActivityInfo> participateInActivityInfos;

    @ApiModelProperty("项目Code")
    private String projectCode;
    @ApiModelProperty("横幅是否过期")
    private Boolean showScaleBanner;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("项目信息")
    public static class ActivityInfo implements Serializable {
        private static final long serialVersionUID = 1L;

        @ApiModelProperty("机构ID")
        private Long orgId;

        @ApiModelProperty("项目ID")
        private Long projectId;

        @ApiModelProperty("文案")
        private String tip;
    }


}
