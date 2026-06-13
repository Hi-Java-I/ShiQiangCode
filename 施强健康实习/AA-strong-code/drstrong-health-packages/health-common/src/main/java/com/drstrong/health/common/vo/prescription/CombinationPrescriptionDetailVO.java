package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.combination.CombinationMedicationVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/8 17:50
 * @ClassName: CombinationPrescriptionDetailVO
 * @Description : 组合方详情VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CombinationPrescriptionDetailVO {

    @ApiModelProperty("互联网医院")
    private Integer agencyId;

    @ApiModelProperty("推荐诊断/中医证型（诊断是1，中医是2）")
    private List<DiagnosisVO> diagnosisList;

    @ApiModelProperty("组合方ID")
    private Long combinationId;

    @ApiModelProperty("组合方编号")
    private String combinationSn;

    @ApiModelProperty("组合方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("有效状态:0-无效,1-有效")
    private Integer efficientStatus;

    @ApiModelProperty("使用状态:0-未使用(手动),1-使用(手动),2-未使用(自动),3-使用(自动)")
    private Integer useState;

    @ApiModelProperty("组合方药品List")
    private List<CombinationMedicationVO> combinationMedicationList;

    @ApiModelProperty("使用次数")
    private Integer frequency;

    @ApiModelProperty("修改次数")
    private Integer modifyFrequency;

    @ApiModelProperty("单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("推荐最小疗程数")
    private Integer recommendedMinTreatments;

    @ApiModelProperty("推荐最大疗程数")
    private Integer recommendedMaxTreatments;

    @ApiModelProperty("组合方价格")
    private String totalPrice;

    @ApiModelProperty("手动/自动生成, 1手动，2自动")
    private Integer buildStatus;
}
