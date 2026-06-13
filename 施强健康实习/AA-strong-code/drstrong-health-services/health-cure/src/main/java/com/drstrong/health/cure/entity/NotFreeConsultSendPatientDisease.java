package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 
 * </p>
 *
 * @author liping
 * @since 2022-06-06
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("not_free_consult_send_patient_disease")
public class NotFreeConsultSendPatientDisease implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 患者就诊记录id
     */
    private String patientDiseaseId;

    /**
     * 问诊id
     */
    private Long consultId;

    /**
     * 群组id
     */
    private String groupId;

    /**
     * 医助id
     */
    private Long doctorAssistantId;

    /**
     * 发送状态：0-未发送，1-已发送，2-取消
     */
    private Integer sendStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;


}
