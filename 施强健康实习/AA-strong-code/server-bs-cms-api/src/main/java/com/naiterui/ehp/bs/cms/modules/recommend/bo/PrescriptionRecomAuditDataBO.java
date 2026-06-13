package com.naiterui.ehp.bs.cms.modules.recommend.bo;

import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.WesternMedicineDetail;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;


@Data
public class PrescriptionRecomAuditDataBO {

    @ApiModelProperty(value = "审核状态")
    private Integer auditStatus;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

    @ApiModelProperty(value = "推荐处方id")
    private Long id;

    @ApiModelProperty(value = "推荐处方名称")
    private String name;

    @ApiModelProperty(value = "药品")
    private List<WesternMedicineDetail> medicines;

    @ApiModelProperty("关联协定方详情")
    private List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses;

    @ApiModelProperty(value = "推荐处方价格")
    private String price;
}