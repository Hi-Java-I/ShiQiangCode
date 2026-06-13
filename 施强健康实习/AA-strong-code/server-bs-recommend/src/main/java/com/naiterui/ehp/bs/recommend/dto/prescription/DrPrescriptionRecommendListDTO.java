package com.naiterui.ehp.bs.recommend.dto.prescription;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @author xushaohua
 */
@ApiModel(value = "医生推荐处方列表请求类")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class DrPrescriptionRecommendListDTO implements Serializable {

    private static final long serialVersionUID = 1;

    @ApiModelProperty(value = "ID")
    private Long drPrescriptionRecommendId;

    @ApiModelProperty(value = "综合搜索字段：处方名、诊断、证型混合搜索")
    private String searchField;

    @ApiModelProperty("审核状态(0:待审核,1:通过,2:不通过)")
    private Integer auditStatus;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐  前端不需要传")
    private Integer agencyId;

    @NotNull(message = "当前页数不能为空")
    @Min(1)
    @ApiModelProperty(value = "当前页数", required = true)
    private Integer pageNo = 1;

    @NotNull(message = "每页条数不能为空")
    @Min(1)
    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize = 10;

    @ApiModelProperty("分类id")
    private Long categoryId;

}
