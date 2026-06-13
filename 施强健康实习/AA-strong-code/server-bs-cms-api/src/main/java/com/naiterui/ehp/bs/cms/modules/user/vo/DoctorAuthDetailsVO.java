package com.naiterui.ehp.bs.cms.modules.user.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 医生认证详情
 * @author gujiadi@cnstrong.cn
 * @since 2022/12/5
 */
@Data
public class DoctorAuthDetailsVO extends DoctorBaseInfoVO{

    private static final long serialVersionUID = 1000302541511647441L;

    @ApiModelProperty(value = "认证审核记录")
    private List<AuditRecordLogsVO> authAuditLogs;

    @ApiModelProperty(value = "修改信息集合")
    private List<String> updateInformation;
}
