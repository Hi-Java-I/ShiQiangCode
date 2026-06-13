package com.drstrong.health.common.vo.combination;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 11:50
 * @ClassName: CombinationPrescriptionVO
 * @Description : 组合方详情VO类
 */
@ApiModel("组合方详情VO类")
@Data
public class CombinationPrescriptionVO {

    /**
     * 修改用的ID
     */
    @ApiModelProperty("组合方ID")
    private Long combinationId;

    @ApiModelProperty("组合方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("排序")
    private Integer sort;

    @ApiModelProperty("组合方药品List")
    private List<CombinationMedicationVO> combinationMedicationList;

    @ApiModelProperty("单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("推荐最小疗程数")
    private Integer recommendedMinTreatments;

    @ApiModelProperty("推荐最大疗程数")
    private Integer recommendedMaxTreatments;

    @ApiModelProperty("使用状态:0-未使用(手动),1-使用(手动),2-未使用(自动),3-使用(自动)")
    private Integer useState;

    @ApiModelProperty("项目ID")
    private List<Long> projectIds;

    @ApiModelProperty("关联医生用户中心ID")
    private List<Long> ucDoctorIds;

    @ApiModelProperty("关联模板项目推荐方编码")
    private List<String> relationCombinationSnList;
}
