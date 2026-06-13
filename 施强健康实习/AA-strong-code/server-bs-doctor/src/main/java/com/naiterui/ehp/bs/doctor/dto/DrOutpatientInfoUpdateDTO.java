package com.naiterui.ehp.bs.doctor.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.hibernate.validator.constraints.Range;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;

/**
 * 医生坐诊机构信息DTO
 */
@Accessors(chain = true)
@Data
@ApiModel("医生坐诊机构编辑DTO")
public class DrOutpatientInfoUpdateDTO {

    @Valid
    @ApiModelProperty(value = "坐诊机构列表", required = true)
    private List<DrOutpatientInfoDTO> drOutpatientInfos;

}