package com.drstrong.health.user.dto.request.scale;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/10/14 16:24
 * @ClassName: ScaleCenterRecordFillRequest
 * @Description : 量表中心量表记录填写入参
 */
@Data
@ApiModel("量表中心量表记录填写入参")
public class ScaleCenterRecordFillRequest {

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("量表结果ID")
    private Long scaleResultId;

    @ApiModelProperty("量表填写JSON")
    private String scaleJson;

    @ApiModelProperty("填写人类型")
    private Integer writingUserType;

    @ApiModelProperty("填写人ucId")
    private Long writingUserId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("量表中心版本号")
    private Integer scaleCenterVersion;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterEvaluationSourceEnum
     */
    @ApiModelProperty("测评来源")
    private Integer scaleEvaluationSource;
}
