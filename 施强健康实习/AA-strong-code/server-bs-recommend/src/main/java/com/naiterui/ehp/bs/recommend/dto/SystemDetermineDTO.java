package com.naiterui.ehp.bs.recommend.dto;

import com.naiterui.ehp.bp.domain.medicationPlan.PatientMedicationSchedule;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.PrescriptionEffectiveness;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author xushaohua
 * @since 2023/9/20
 */
@Data
@Accessors(chain = true)
public class SystemDetermineDTO {

    @ApiModelProperty(value = "判定的依据处方")
    private MedicationRecom determineByMedicationRecom;

    @ApiModelProperty(value = "被判定的处方")
    private MedicationRecom determinedMedicationRecom;

    @ApiModelProperty(value = "用药计划")
    private PatientMedicationSchedule schedule;

    /**
     * 初始数据来源：1-系统续方判定 2-系统非续方 3-BD工单 4-BD其他  5-健管工单 6-健管其他
     * @see com.drstrong.health.common.enums.PrescriptionEffectivenessSourceEnum
     */
    private Integer originalSource;

    @ApiModelProperty(value = "最终被判定的处方（包括同一天判定的）")
    private List<MedicationRecom> finalDetermineMedicationRecoms;

    @ApiModelProperty(value = "用药计划 包含未过滤的")
    private List<PatientMedicationSchedule> scheduleList;

    @ApiModelProperty(value = "判定结果")
    private List<PrescriptionEffectiveness> prescriptionEffectivenessList;

    @ApiModelProperty(value = "用药周期  仅处理历史数据需要用到")
    private Integer medicationCycle;

}
