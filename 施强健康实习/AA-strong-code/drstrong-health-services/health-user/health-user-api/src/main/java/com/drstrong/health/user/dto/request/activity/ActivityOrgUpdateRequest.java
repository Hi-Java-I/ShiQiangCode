package com.drstrong.health.user.dto.request.activity;

import com.drstrong.health.common.vo.PageParamsVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ActivityOrgUpdateRequest{

    @ApiModelProperty("id")
    @NotNull(message = "id is null")
    private Long id;

    @ApiModelProperty("机构名称")
    @NotBlank(message = "orgName is null")
    private String orgName;

    @ApiModelProperty("负责人")
    @NotBlank(message = "leaderName is null")
    private String leaderName;

    @ApiModelProperty("计划任务数")
    @NotNull(message = "planTaskCount is null")
    private Integer planTaskCount;


    @ApiModelProperty("患者二维码")
    @NotNull(message = "patientQrcode is null")
    private String patientQrcode;

}
