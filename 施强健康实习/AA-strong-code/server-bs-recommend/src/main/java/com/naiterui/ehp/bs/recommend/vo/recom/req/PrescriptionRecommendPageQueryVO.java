package com.naiterui.ehp.bs.recommend.vo.recom.req;

import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 西药推荐处方、历史处方、常用处方查询VO
 */
@Data
public class PrescriptionRecommendPageQueryVO implements Serializable {

    private static final long serialVersionUID = 6035658670602120642L;
    @ApiModelProperty(value = "医生ID", required = true)
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;
    @ApiModelProperty(value = "患者ID", required = true)
    @NotNull(message = "患者ID不能为空")
    private Long patientId;

//    @ApiModelProperty("patientProfileId 就诊人ID")
//    private Long patientProfileId;

    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "常用方关键字搜索")
    private String commonKeyWord;

    @NotNull(message = "处方类型不能为空")
    @Min(1)
    @Max(3)
    @ApiModelProperty(value = "处方类型：1 推荐处方, 2 历史处方, 3 常用处方", required = true)
    private Integer type;
    @NotNull(message = "当前页数不能为空")
    @Min(1)
    @ApiModelProperty(value = "当前页数", required = true)
    private Integer pageNo;
    @NotNull(message = "每页条数不能为空")
    @Min(1)
    @ApiModelProperty(value = "每页条数", required = true)
    private Integer pageSize;

}
