package com.drstrong.health.common.vo.prescription;

import cn.hutool.core.collection.CollUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "处方实例信息", description = "处方实例信息")
public class PrescriptionInstanceInfoVO implements Serializable {

    private static final long serialVersionUID = 31548088309982014L;

    @ApiModelProperty(value = "处方实例id")
    private Long recommendId;

    @ApiModelProperty(value = "处方实例类型,1西药 2中药")
    private Long recommendType;

    @ApiModelProperty(value = "处方实例编号")
    private String serialNumber;

    @ApiModelProperty("处方编码")
    private String prescriptionSn;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "处方实例价格，单位：元")
    private BigDecimal price;

    @ApiModelProperty(value = "开方数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "处方实例中医证型列表")
    private List<DiagnosisVO> chineseDiagnosis;

    @ApiModelProperty(value = "处方实例西医诊断列表")
    private List<DiagnosisVO> westernDiagnosis;

    public List<String> getAllDiagnosisName() {
        if (CollUtil.isEmpty(chineseDiagnosis)) {
            chineseDiagnosis = Lists.newArrayList();
        }
        if (CollUtil.isEmpty(westernDiagnosis)) {
            westernDiagnosis = Lists.newArrayList();
        }
        chineseDiagnosis.addAll(westernDiagnosis);
        return chineseDiagnosis.stream().map(DiagnosisVO::getName).filter(Objects::nonNull).collect(Collectors.toList());
    }

    public String getAllDiagnosisNameToStr(String joinStr) {
        return String.join(joinStr, getAllDiagnosisName());
    }
}
