package com.naiterui.ehp.bs.recommend.vo.dto;


import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.naiterui.ehp.bp.bo.doctor.RecomUserInfoBO;
import com.naiterui.ehp.bs.recommend.bean.DrMedicationRecomInfo;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseMedicinePrescriptionAddVO;
import com.naiterui.ehp.bs.recommend.vo.health.HealthPrescriptionResultVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecomParamVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class RecomEsignDTO {

    /**
     * 处方笺实例对象
     */
    private MedicationRecom recom;

    /**
     * 处方用户信息
     */
    private RecomUserInfoBO userInfoBO;

    /**
     * 处方笺实例信息对象
     */
    private DrMedicationRecomInfo medicationRecomInfo;

    /**
     * 推荐用药明细
     */
    private List<RecomItemParamVO> itemParamVO;

    /**
     * 医生免签授权状态
     */
    private Integer authorizeSign;

    /**
     * 西药拆方参数
     */
    private RecomParamVO recomParamVO;

    /**
     * 中医处方实例参数VO
     */
    private ChineseMedicinePrescriptionAddVO addVO;

    /**
     * 健康辅助方
     */
    private List<HealthPrescriptionResultVO> healthPrescriptions;

    @ApiModelProperty("内部发送使用")
    private Boolean combinationSend = Boolean.FALSE;

    @ApiModelProperty(value = "父处方实例编号",hidden = true)
    private String parentInstanceSn;

    @ApiModelProperty(value = "联合Im消息",hidden = true)
    @Deprecated
    private Boolean sendUnionImMsg = Boolean.TRUE;

    @ApiModelProperty(value = "医生自设费用(元)")
    private BigDecimal doctorSelfSetFee;

    @ApiModelProperty(value = "预病历Id")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "预病历类型，类型1：西药联合，2：配方颗粒，3：用药建议")
    private Integer advanceMedicalRecordType;

//    @ApiModelProperty(value = "版本号(兼容使用)",hidden = true)
//    private String version;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;
}
