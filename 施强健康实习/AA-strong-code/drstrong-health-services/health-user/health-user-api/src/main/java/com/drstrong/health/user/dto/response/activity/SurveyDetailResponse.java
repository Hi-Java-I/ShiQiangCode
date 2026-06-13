package com.drstrong.health.user.dto.response.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/4/23 15:04
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问卷填写详情 出参")
public class SurveyDetailResponse implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("患者unionId")
    private String unionId;
    @ApiModelProperty("患者id")
    private Long patientUcUserId;
    @ApiModelProperty("姓名")
    private String patientName;
    @ApiModelProperty("年龄")
    private Integer patientAge;
    @ApiModelProperty("手机号码")
    private Long phoneNumber;
    @ApiModelProperty("填写状态")
    private Integer scaleStatus;
    @ApiModelProperty("填写状态 名称")
    private String scaleStatusName;
    @ApiModelProperty("扫码时间")
    private String scanTime;
    @ApiModelProperty("完成问卷时间")
    private String completeSurveyTime;
}
