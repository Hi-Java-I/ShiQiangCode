package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.naiterui.ehp.bs.recommend.vo.DrCommonPrescriptionDetailVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@Builder
public class CmsCommonPrescriptionVO implements Serializable {

    private static final long serialVersionUID = -1404571108602265434L;

    @ApiModelProperty(value = "常用方ID")
    private Long id;

    @ApiModelProperty(value = "常用方名")
    private String name;

    @ApiModelProperty(value = "诊断名称")
    private String diagnoses;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "使用次数")
    private Integer frequency;

    @ApiModelProperty(value = "推荐方Id")
    private Long prescriptonId;

    @ApiModelProperty(value = "药品详情")
    private List<DrCommonPrescriptionDetailVO> drCommonPrescriptionDetailVOS;
}
