package com.drstrong.health.user.dto.response;

import com.drstrong.health.common.vo.prescription.SimpleAdvanceMedicalRecordInfoVO;
import com.drstrong.health.user.vo.scale.ScaleCenterPushDrugVO;
import com.drstrong.health.user.vo.scale.ScaleCenterResultSceneVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/14 16:26
 * @ClassName: ScaleCenterRecordFillResponse
 * @Description : 量表中心结果填写返回类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterRecordFillResponse {

    @ApiModelProperty("量表结果ID（健康表）")
    private Long id;

    @ApiModelProperty("量表中心量表ID")
    private Long scaleCenterId;

    @ApiModelProperty("填写人类型")
    private Integer writingUserType;

    @ApiModelProperty("填写人用户ID（ucId）")
    private Long writingUserId;

    @ApiModelProperty("填写就诊人id")
    private Long writingProfileId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("量表填写状态，0-未填写，1-已填写")
    private Integer scaleStatus;

    @ApiModelProperty("关联量表结果ID")
    private Long scaleResultId;
}
