package com.naiterui.ehp.bs.recommend.controller.request;

import com.drstrong.health.assistant.PageVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class ImportPrescriptionRequest extends PageVO<ImportPrescriptionRequest> {
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;
    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("病症ID")
    private List<Long> diagnosisIdList;

    @ApiModelProperty(value = "诊断", required = true)
    private List<Diagnosis> diagnoses;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;
    @ApiModelProperty(value = "处方实列父SN",hidden = true)
    private List<String> parentSn;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方编码")
    private List<String> prescriptionSnList;

    @ApiModelProperty("购买状态 0:未购 1:部分购买 2:全部购买")
    private Integer buyState;

    @ApiModelProperty(value = "处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方",hidden = true)
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "常用方关键字搜索")
    private String commonKeyWord;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方 ")
    private Integer recomType;

    @ApiModelProperty(value = "父处方关联表的id,仅作为查询使用", hidden = true)
    private List<Long> parentIds;

    @ApiModelProperty(value = "当前登录的角色(做BD端/医生端兼容)")
    private Integer currentRoleId;

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize;
    }

    public void setPageNo(Integer pageNo){
        this.pageNo = pageNo;
    }

}
