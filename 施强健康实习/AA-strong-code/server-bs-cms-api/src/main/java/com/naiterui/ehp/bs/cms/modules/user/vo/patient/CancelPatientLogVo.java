package com.naiterui.ehp.bs.cms.modules.user.vo.patient;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2025/8/5 17:43
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("患者注销日志详情")
public class CancelPatientLogVo implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String LOG_SOURCE = "cancel_patient";
    private static final String OPERATION_TYPE_VALUE_CANCEL = "手动注销";

    private static final String OPERATION_CONTENT_VALUE = "注销患者：%s %s";

    @ApiModelProperty("注销时间")
    private Date cancelTime;

    @ApiModelProperty("操作人名称")
    private String operatorName;

    @ApiModelProperty("操作人Id")
    private String operatorId;

    @ApiModelProperty("患者手机号")
    private String patientPhone;

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者Id")
    private String patientId;

    @ApiModelProperty("操作类型")
    private String operationTypeValue;

    @ApiModelProperty("操作内容")
    private String operationContent;

    public String getOperationTypeValue() {
        return StrUtil.isBlank(operationTypeValue) ? OPERATION_TYPE_VALUE_CANCEL : operationTypeValue;
    }

    public String getOperationContent() {
        return String.format(OPERATION_CONTENT_VALUE, patientName, patientPhone);
    }
}
