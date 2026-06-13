package com.drstrong.health.common.vo.combination;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @Author Zan
 * @Create 2024/12/31 16:59
 * @ClassName: CombinationPrescriptionInfoVO
 * @Description : 组合方列表VO类
 */
@ApiModel("组合方列表VO类")
@Data
public class CombinationPrescriptionInfoVO {

    @ApiModelProperty("组合方ID")
    private Long id;

    @ApiModelProperty("组合方编号")
    private String combinationSn;

    @ApiModelProperty("排序值")
    private Integer sort;

    @ApiModelProperty("诊断/证型List")
    private List<DiagnosisVO> diagnosisList;

    @ApiModelProperty("组合方名称")
    private String combinationPrescriptionName;

    @ApiModelProperty("协定方来源")
    private Integer sourceType;

    @ApiModelProperty("组合方类型")
    private Integer combinationType;

    @ApiModelProperty("药品信息(产品名称)")
    private List<CombinationMedicationVO> combinationMedicationList;

    @ApiModelProperty("是否包含协定方")
    private Boolean containsPrescription;

    @ApiModelProperty("互联网医院ID")
    private Integer agencyId;

    @ApiModelProperty("有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty("使用状态：0 未使用 1 使用")
    private Integer useState;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createAt;

    @ApiModelProperty("单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("推荐最小疗程数")
    private Integer recommendedMinTreatments;

    @ApiModelProperty("推荐最大疗程数")
    private Integer recommendedMaxTreatments;

    @ApiModelProperty("下架时间")
    private Date offlineTime;

    @ApiModelProperty("已下架天数")
    private Integer offlineDays;

    @ApiModelProperty("推荐方价格")
    private BigDecimal price;

    @ApiModelProperty("用药周期")
    private String medicalCycle;

    public void setOfflineTime(Date offlineTime) {
        this.offlineTime = offlineTime;
        if (offlineTime != null) {
            offlineDays = (int) DateUtil.between(offlineTime, new Date(), DateUnit.DAY);
        }
    }
}
