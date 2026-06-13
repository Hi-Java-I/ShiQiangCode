package com.drstrong.health.cure.request.cure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import net.bytebuddy.implementation.bind.annotation.Default;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Null;
import java.io.Serializable;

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
@ApiModel("全局图文咨询费保存或者更新 入参")
public class SaveOrUpdateGlobalConsultFeeRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    @ApiModelProperty("咨询费ID,更新时传入即可")
    private Long consultFeeConfigId;
    @ApiModelProperty("医生账户中心Id,为0表示全局默认")
    private Long ucDoctorId;
    @ApiModelProperty("服务类型：0图文问诊、1音视频问诊、2电话咨询")
    private Integer serviceType;
    @ApiModelProperty("收费金额，前端传入的单位为：元")
    @NotNull(message = "收费金额不能为空")
    @Min(value = 0L, message = "收费金额不能小于0")
    private Long charge;
    @ApiModelProperty("问诊对话次数(-1表示无限次)")
    @Min(value = -1L, message = "问诊对话次数不正确")
    private Long times;
    @ApiModelProperty("问诊时长，前端图文传入的单位为：小时，电话问诊传递单位为：分钟")
    @NotNull(message = "问诊时长不能为空")
    @Min(value = 1L, message = "问诊时长不能小于1")
    private Long duration;
    @ApiModelProperty("操作人Id")
    private Long operatorId;
    @ApiModelProperty("操作人Id类型")
    private Integer operatorRole;
}
