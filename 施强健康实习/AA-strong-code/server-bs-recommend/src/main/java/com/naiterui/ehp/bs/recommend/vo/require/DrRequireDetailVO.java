package com.naiterui.ehp.bs.recommend.vo.require;

import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@ApiModel(value = "DrRequireDetailVO", description = "医生端求药上次处方详情信息")
public class DrRequireDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "原处方id")
    private Long recommendId;

    @ApiModelProperty(value = "求药id")
    private Long requireId;

    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    @ApiModelProperty(value = "患者Id")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者头像url")
    private String patientHeadUrl;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;

    @ApiModelProperty(value = "推荐时间")
    private Long recomTime;

    @ApiModelProperty(value = "诊断信息")
    private List<String> diagnosis;

    @ApiModelProperty(value = "求药时间")
    private Long requiredTime;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "处方药品列表")
    private List<MedicationRecomDetailRequireVO> detailVO;

    @ApiModelProperty(value = "上次处方总价格,单位元")
    private BigDecimal price;
}
