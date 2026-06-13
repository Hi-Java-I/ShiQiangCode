package com.naiterui.ehp.bs.emr.dto.request;

import com.naiterui.ehp.bs.emr.dto.ShareDiseaseCaseItemDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lx
 * @date 2023/3/23 10:07
 */
@Data
@ApiModel("ShareDiseaseCaseRequest")
public class ShareDiseaseCaseRequest {

    @ApiModelProperty(value = "接收者")
    @NotBlank(message = "接收者不能为空")
    private String to;

    @ApiModelProperty(value = "名称")
    @NotBlank(message = "名称不能为空")
    private String caseName;

    @ApiModelProperty(value = "描述")
    @NotBlank(message = "描述不能为空")
    private String caseDesc;

    @ApiModelProperty(value = "医生id")
    @NotNull(message = "医生id不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "患者id")
    @NotNull(message = "患者id不能为空")
    private Long patientId;

    @ApiModelProperty(value = "明细项")
    @NotEmpty(message = "明细项不能为空")
    private List<ShareDiseaseCaseItemDTO> items;

}
