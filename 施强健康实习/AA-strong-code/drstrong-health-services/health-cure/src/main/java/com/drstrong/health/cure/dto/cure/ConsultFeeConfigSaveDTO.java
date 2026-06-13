package com.drstrong.health.cure.dto.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2025/10/29 14:35
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("图文咨询费或电话咨询费保存或者更新 入参")
public class ConsultFeeConfigSaveDTO implements Serializable {
    private static final long serialVersionUID = 1L;
    @ApiModelProperty("图文咨询费或电话咨询费ID,更新时传入即可")
    private Long consultFeeConfigId;
    @ApiModelProperty("图文咨询费或电话咨询费ID,批量更新时传入即可")
    private Set<Long> consultFeeConfigIdList;
    @ApiModelProperty("咨询类型: 0-图文问诊，1-视频问诊，2-电话问诊")
    private Integer serviceType;
    @ApiModelProperty("医生账户中心Id,为0表示全局默认")
    private Long ucDoctorId;
    @ApiModelProperty("患者账户中心Id,为0表示全局默认")
    private Long ucPatientId;
    @ApiModelProperty("患者账户中心Id,批量设置时需要")
    private Set<Long> ucPatientIdList;
    @ApiModelProperty("收费金额，单位：分")
    private Long charge;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    private Long times;
    @ApiModelProperty("问诊时长，单位：分")
    private Long duration;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人Id类型")
    private Integer operatorRole;
    @ApiModelProperty("配置启用状态")
    private Integer configStatus;
}
