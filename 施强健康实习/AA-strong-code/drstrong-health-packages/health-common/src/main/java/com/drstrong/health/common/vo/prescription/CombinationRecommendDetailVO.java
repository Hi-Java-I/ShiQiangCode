package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/27 10:52
 * @ClassName: CombinationRecommendDetailVO
 * @Description : 推荐方详情VO类（组合方）
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("推荐方详情VO类（组合方）")
public class CombinationRecommendDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("推荐方id")
    private Long combinationId;

    @ApiModelProperty("业务名称(推荐方名称)")
    private String businessName;

    @ApiModelProperty("业务编码(推荐方编码)")
    private String businessCode;

    @ApiModelProperty("推荐方业务类型 1:协定方,4:推荐处方,5:健康用品,7:中西成药,10:联合用药")
    private Integer combinationBusinessType;

    @ApiModelProperty("推荐方业务子类型(后端排序用)")
    private Integer combinationBusinessSubType;

    @ApiModelProperty("推荐方总金额(元)")
    @Builder.Default
    private BigDecimal totalPrice = BigDecimal.ZERO;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("推荐方药品明细信息")
    private List<PrescriptionRecommendedDetailVO.RecommendedDetailVO> recommendedDetailVOList;

    @ApiModelProperty("推荐方协定方明细信息")
    private List<ProtocolPrescriptionVO> protocolPrescriptionVOList;

    @ApiModelProperty("推荐处方（推荐套餐）详情信息")
    private List<PrescriptionRecommendedDetailVO> prescriptionRecomDetailVOList;

    @ApiModelProperty("推荐方开具次数")
    private Integer frequency;

    @ApiModelProperty("单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("推荐最小疗程数")
    private Integer recommendedMinTreatments;

    @ApiModelProperty("推荐最大疗程数")
    private Integer recommendedMaxTreatments;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

    @ApiModelProperty("医院名称")
    private String hospitalName;

    @ApiModelProperty("职级:0-医师,1-副主任医师,2-主任医师,3-主治医师,4-主院医师")
    private String title;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("协定方特殊配置 0默认 1不带入诊断")
    private Integer diagnosisSpecialType;

    @ApiModelProperty("协定方特殊配置 0默认 1不带入证型")
    private Integer syndromeSpecialType;

    @ApiModelProperty("是否是虚拟推荐方，true是，false不是")
    private Boolean virtualCombinationFlag;

    @ApiModelProperty("关联的上一次治疗方案SN（虚拟推荐方关联）")
    private String associationInstanceSn;
}
