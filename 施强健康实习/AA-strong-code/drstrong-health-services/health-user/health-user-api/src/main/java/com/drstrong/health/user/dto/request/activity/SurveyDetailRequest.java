package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2025/4/23 14:56
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("问卷填写详情 入参")
public class SurveyDetailRequest extends PageRequestDTO implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;

    @ApiModelProperty("项目id")
    private Long projectId;
    @ApiModelProperty("机构id")
    private Long orgId;

    @ApiModelProperty("机构id")
    private Set<Long> orgIds;
    @ApiModelProperty("患者id")
    private Long patientUcUserId;
    @ApiModelProperty("姓名")
    private String patientName;
    @ApiModelProperty("手机号码")
    private Long phoneNumber;
    @ApiModelProperty("填写状态")
    private Integer scaleStatus;
    @ApiModelProperty("扫码开始时间")
    private String scanStartTime;
    @ApiModelProperty("扫码结束时间")
    private String scanEndTime;
    @ApiModelProperty("完成问卷开始时间")
    private String completeSurveyStartTime;
    @ApiModelProperty("完成问卷结束时间")
    private String completeSurveyEndTime;

    @ApiModelProperty("操作人Id")
    private Long operateId;
}
