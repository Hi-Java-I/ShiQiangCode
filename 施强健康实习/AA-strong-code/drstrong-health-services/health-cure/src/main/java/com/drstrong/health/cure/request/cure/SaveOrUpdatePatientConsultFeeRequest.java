package com.drstrong.health.cure.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Set;

/**
 * @author liuqiuyi
 * @date 2025/10/29 17:44
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("指定患者的图文咨询费保存或者更新 入参")
public class SaveOrUpdatePatientConsultFeeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("图文咨询费ID,更新时传入即可")
    private Set<Long> consultFeeConfigIdList;
    @ApiModelProperty("医生账户中心Id")
    private Long ucDoctorId;
    @ApiModelProperty("患者账户中心Id,批量设置时需要")
    private Set<Long> ucPatientIdList;
    @ApiModelProperty("服务类型 0-图文问诊，2-电话问诊")
    private Integer serviceType;
    @ApiModelProperty("收费金额，前端传入的单位为：元")
    @NotNull(message = "收费金额不能为空")
    @Min(value = 0L, message = "收费金额不能小于0")
    private Long charge;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    @NotNull(message = "问诊对话次数不能为空")
    @Min(value = -1L, message = "问诊对话次数不正确")
    private Long times;
    @ApiModelProperty("问诊时长，前端传入的单位为：小时")
    @NotNull(message = "问诊时长不能为空")
    @Min(value = 1L, message = "问诊时长不能小于1")
    private Long duration;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人Id类型")
    private Integer operatorRole;
}
