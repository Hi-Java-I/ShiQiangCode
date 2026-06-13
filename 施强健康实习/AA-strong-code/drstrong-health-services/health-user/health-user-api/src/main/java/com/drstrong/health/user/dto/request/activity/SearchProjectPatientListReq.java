package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author huangpeng
 * @description SearchProjectPatientListReq
 * @since 2025/3/18
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class SearchProjectPatientListReq extends PageParamsVO implements Serializable {

    @NotNull(message = "项目编码不能为空")
    @ApiModelProperty("项目code")
    private String projectCode;

    @ApiModelProperty("患者姓名")
    private String patientName;

}
