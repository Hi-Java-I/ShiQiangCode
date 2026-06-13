package com.drstrong.health.common.followup;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author huangpeng
 * @description PatientFollowUpPlanCardVO
 * @since 2025/8/6
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("患者工作台诊疗记录(疗效反馈)VO对象")
public class PatientFollowUpPlanCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("卡片类型：1：疗效跟踪 2：疗效反馈")
    private Integer cardType;

    @ApiModelProperty("卡片id")
    private Long followUpPlanCardId;

    @ApiModelProperty("疗效反馈评价结果")
    private Integer flowResultStatus;

    @ApiModelProperty("患者ucid")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("处方编号")
    private String serialNumbers;

    @ApiModelProperty("群ID")
    private String groupId;

    @ApiModelProperty("私聊群ID")
    private String privateGroupId;

    @ApiModelProperty("用药计划id")
    private Long medicationScheduleId;

    @ApiModelProperty("im消息id")
    private String msgId;

    @ApiModelProperty("用药结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime endTime;

    @ApiModelProperty("实际用药时间")
    private String medicationEndDate;

    @ApiModelProperty("处方药品详情列表")
    private List<MedicineDetailVO> medicineDetailVOList;

    @ApiModelProperty("处方创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm")
    private LocalDateTime createTime;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方药品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("sku图片")
        private String image;

        @ApiModelProperty("数量")
        private BigDecimal quantity;
    }
}
