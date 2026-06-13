package com.drstrong.health.assistant.model.dto;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import com.drstrong.health.common.response.cure.CureReserveInfoResponse;
import com.drstrong.health.common.vo.cure.CureConsultPatientDateVO;
import com.drstrong.health.user.dto.PatientPersonalDoctorDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName RequireFollowHitSceneDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/19 20:46
 */
@Data
public class RequireFollowHitSceneDTO implements Serializable {
    private static final long serialVersionUID = 202411192047523523L;

    @ApiModelProperty("患者ucID")
    private Long ucPatientId;

    @ApiModelProperty("医生ucID")
    private Long ucDoctorId;

    @ApiModelProperty("创建场景命中标签")
    private Integer recordHitScene;

    @ApiModelProperty("创建场景命中详情")
    private String recordHitSceneDetail;

    @ApiModelProperty("命中标签时间")
    private Date recordHitSceneTime;

    /**
     * 患者未绑定，存patient的id；
     * 患者绑定未发起问诊，存patient_personal_doctor的id；
     * 患者问诊未开方，存cure_consult的id；
     * 患者开方无复诊日期，存dr_medication_recom的id
     * 患者补充诊疗无复诊日期，存patient_disease的id
    **/
    @ApiModelProperty("预生成命中场景关联相关id")
    private String recordHitBusinessId;

    /**
     * 患者未绑定，存patient的id；
     * 患者绑定未发起问诊，存patient_personal_doctor的id；
     * 患者问诊未开方，存cure_consult的id；
     * 患者开方无复诊日期，存dr_medication_recom的id
     * 患者补充诊疗无复诊日期，存patient_disease的id
     **/
    @ApiModelProperty("实际生成的时候，命中场景关联相关id")
    private String pushHitBusinessId;
}
