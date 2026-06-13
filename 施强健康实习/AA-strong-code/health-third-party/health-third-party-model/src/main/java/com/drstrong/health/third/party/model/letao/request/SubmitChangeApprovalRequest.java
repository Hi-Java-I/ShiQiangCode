package com.drstrong.health.third.party.model.letao.request;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2025/10/16 16:51
 */
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("提交合作周期变更申请的 参数")
public class SubmitChangeApprovalRequest implements Serializable {
    private static final long serialVersionUID = 2669293150219020249L;
    private static final String SEPARATOR = " | ";
    private static final String WOMAN_CODE = "F";
    private static final String WOMAN = "女";
    private static final String MAN_CODE = "M";
    private static final String MAN = "男";

    @ApiModelProperty(value = "事件名称")
    @NotBlank(message = "事件名称不能为空")
    private String eventName;

    @ApiModelProperty(value = "表单code")
    @NotBlank(message = "表单code不能为空")
    private String workflowCode;

    @ApiModelProperty(value = "申请人对应的ERP账号")
    @NotBlank(message = "申请人对应的ERP账号不能为空")
    private String operateErpSn;

    @ApiModelProperty(value = "客户姓名")
    @NotBlank(message = "客户姓名不能为空")
    private String clientName;

    @ApiModelProperty(value = "客户对应的ERP账号")
    @NotBlank(message = "客户对应的ERP账号不能为空")
    private String clientErpSn;

    @ApiModelProperty(value = "客户信息 （格式示例：男 | 男科 | 副主任医生 | 浙江省人民医院）")
    @NotBlank(message = "客户信息 不能为空")
    private String clientInfo;

    @ApiModelProperty(value = "绑定的BD （格式示例：四大区-浙江二-丽水宣传推广处 王丽波）")
    private String bindBd;

    @ApiModelProperty(value = "当前阶段")
    @NotBlank(message = "当前阶段 不能为空")
    private String currentStage;

    @ApiModelProperty(value = "变更阶段")
    @NotBlank(message = "变更阶段 不能为空")
    private String changeStage;

    @ApiModelProperty(value = "阶段标准")
    @NotBlank(message = "阶段标准 不能为空")
    private String stageStandard;

    @ApiModelProperty(value = "证据材料跳转链接")
    private String evidenceMaterialUrl;

    @ApiModelProperty(value = "补充说明")
    private String additionalRemarks;

    public static String buildClientInfoStr(String sex, String departmentName, String titleName, String hospitalName) {
        StringBuilder sb = new StringBuilder();
        if (ObjectUtil.equals(WOMAN_CODE, sex)) {
            sb.append(WOMAN).append(SEPARATOR);
        } else if (ObjectUtil.equals(MAN_CODE, sex)) {
            sb.append(MAN).append(SEPARATOR);
        }
        if (StrUtil.isNotBlank(departmentName)) {
            sb.append(departmentName).append(SEPARATOR);
        }
        if (StrUtil.isNotBlank(titleName)) {
            sb.append(titleName).append(SEPARATOR);
        }
        if (StrUtil.isNotBlank(hospitalName)) {
            sb.append(hospitalName);
        }
        return sb.toString();
    }
}
