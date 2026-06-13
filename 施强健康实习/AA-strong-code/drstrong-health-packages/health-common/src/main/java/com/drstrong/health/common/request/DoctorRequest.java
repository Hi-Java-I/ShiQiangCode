package com.drstrong.health.common.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;


@Data
@ApiModel(value = "DoctorRequest", description = "医生查询分页入参")
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class DoctorRequest implements Serializable {

    private static final long serialVersionUID = 6531219751975305393L;
    @ApiModelProperty(value = "医生ID")
    private Long id;

    @ApiModelProperty(value = "医生名称")
    private String name;

    @ApiModelProperty(value = "页码")
    @NotNull(message = "页面不能为空")
    private Integer pageNum;

    @ApiModelProperty(value = "页大小")
    @NotNull(message = "页大小不能为空")
    private Integer pageSize;

    @ApiModelProperty(value = "科室id")
    private Integer departmentId;

    @ApiModelProperty(value = "医院id")
    private Integer hospitalId;

}
