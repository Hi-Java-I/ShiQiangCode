package com.drstrong.health.common.vo.scale;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/10/14 17:16
 * @ClassName: SurveySendCheckParamVO
 * @Description : 量表发送参数校验VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("量表发送参数校验VO类")
public class SurveySendCheckParamVO {

    /**
     * 传id和surveyType即可
     */
    @ApiModelProperty("量表对象")
    private List<SurveyVO> surveyVOList;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("发送时间")
    private Long sendTime;

    @ApiModelProperty(value = "销售ID/辅助账号ID")
    private Long businessId;
}
