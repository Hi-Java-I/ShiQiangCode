package com.drstrong.health.common.vo.combination;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/1/20 9:12
 * @ClassName: ImportCombinationVO
 * @Description : 导入推荐方VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("导入推荐方VO类")
public class ImportCombinationVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("排序值")
    private Integer sort;

    @ApiModelProperty("西医诊断")
    private String westernDiagnosisList; // 逗号隔开的诊断

    @ApiModelProperty("中医证型")
    private String chineseDiagnosisList; // 逗号隔开的证型

    @ApiModelProperty("推荐方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("单疗程天数")
    private String singleTreatmentDays; // 几天

    @ApiModelProperty("推荐疗程数")
    private String recommendedTreatments; // 2-3 or 2

    @ApiModelProperty("互联网医院, 1海南，2桐庐")
    private String agencyName;

    @ApiModelProperty("产品List")
    private List<CombinationMedicationVO> combinationMedicationVOList;

    @ApiModelProperty(value = "操作人Id")
    private Long operationId;

    @ApiModelProperty(value = "操作人姓名")
    private String operatorUcName;

    @ApiModelProperty("项目ID")
    private String projectIds;

    @ApiModelProperty("关联医生用户中心ID")
    private String ucDoctorIds;

    @ApiModelProperty("关联模板项目推荐方编码")
    private String relationCombinationSnList;
}
