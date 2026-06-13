package com.naiterui.ehp.bs.recommend.vo.recom;

import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.enums.RecommendBuyMedicineStatusDisplayEnum;
import com.naiterui.ehp.bs.recommend.util.PrescriptionActivityFlagUtil;
import com.naiterui.ehp.bs.recommend.vo.MedicationRecomDetailVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Data
@Accessors(chain = true)
public class OnlinePrescriptionVO {
    @ApiModelProperty(value = "处方id")
    private Long id;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

/*    @ApiModelProperty(value = "订单id")
    private String orderId;*/

    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "子订单ID集合")
    private List<Long> orderIdList;

    private Long ucDoctorId;
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名 ")
    private String patientName;

    @ApiModelProperty(value = "患者头像")
    private String patientHeadUrl;

    @ApiModelProperty(value = "医生姓名 ")
    private String doctorName;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方")
    private Integer recomType;

    @ApiModelProperty(value = "西药药品 list")
    private List<MedicationRecomDetailVO> recomDetailVOList;

    @ApiModelProperty(value = "中药小计")
    private String summation;

    @ApiModelProperty(value = "中药药品详情")
    private String medicineDetail;

    @ApiModelProperty(value = "中药用法用量")
    private String usageDosage;

    @ApiModelProperty(value = "推荐有无修改 0否 1是 2不记修改")
    private Integer isModify;

    @ApiModelProperty(value = "是否购药，0：未购，1：已全部购买，2：待支付，3：部分购买, 4:已取消 ")
    private Integer status;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;

    @ApiModelProperty(value = "临观活动名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "关联随访计划id")
    private Long daPlanId;

    @ApiModelProperty(value = "就诊诊断")
    private String diagnosis;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

    @ApiModelProperty(value = "处方开具时间")
    private Date presSendTime;

    @ApiModelProperty(value = "处方购买时间")
    private Date purchaseTime;

    @ApiModelProperty(value = "推荐有效期")
    private Date expireAt;

    @ApiModelProperty(value = "处方名称")
    private String recomName;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 4新建处方")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "处方购买状态，0未购、1已购、2失效")
    private Integer buyStatus;

    @ApiModelProperty(value = "售后状态，0未售后、1售后")
    private Integer refundStatus;

    @ApiModelProperty(value = "临观标志描述")
    private String activityFlagDesc;

    @ApiModelProperty(value = "判定状态：-1 不展示 0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer effectivenessResult;

    @ApiModelProperty(value = "判定按钮：0-不展示  1-展示")
    private Integer determineFlag;

    @ApiModelProperty(value = "修改按钮：0-不展示  1-展示")
    private Integer determineUpdateFlag;

    private Integer instanceBusinessType;

    private Integer postsNum;

    private String prescriptionName;

    @ApiModelProperty(value = "复诊提醒时间")
    private Date planEndDate;



    public Integer getBuyStatus() {
        return RecommendBuyMedicineStatusDisplayEnum.getDisplayCodeByCodeAndExpireDate(this.status, this.expireAt);
    }

    public Integer getRefundStatus() {
        return refundStatus > 0 ? 1: 0;
    }

    public String getActivityFlagDesc() {
        return PrescriptionActivityFlagUtil.getActivityFlagDescForOnlineRecom(this.activityFlag, this.prescriptionSource, this.isModify, this.cureStatus, this.accountStatus);
    }

    /**
     * 线上处方批量填充药品
     * */
    public static void fillBatchMedication(List<OnlinePrescriptionVO> onlinePrescriptionVOList,List<MedicationRecomDetailVO> medicationRecomDetailVOList){
        Map<Long, List<MedicationRecomDetailVO>> listMap = medicationRecomDetailVOList.stream().collect(Collectors.groupingBy(MedicationRecomDetailVO::getRecommendId));
        onlinePrescriptionVOList.forEach(onlinePrescriptionVO -> {
            //西药处方
            Integer recomType = onlinePrescriptionVO.getRecomType();
            if (recomType.equals(MedicationRecom.RECOM_TYPE_WESTERN)){
                List<MedicationRecomDetailVO> medicationList = listMap.get(onlinePrescriptionVO.getId());
                onlinePrescriptionVO.setRecomDetailVOList(medicationList);
            }
        });

    }

}
