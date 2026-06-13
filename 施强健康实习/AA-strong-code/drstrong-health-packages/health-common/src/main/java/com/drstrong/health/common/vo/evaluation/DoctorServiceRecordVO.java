package com.drstrong.health.common.vo.evaluation;

import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 医生服务记录
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Data
public class DoctorServiceRecordVO implements Serializable {

    private static final long serialVersionUID = -1708813731083492288L;

    /**
     * 服务记录ID
     */
    private Long id;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者姓名
     */
    private String patientName;

    /**
     * 服务类型，1-线下预约 2-复诊复购 3-患者关怀
     */
    private Integer serviceType;

    /**
     * 跟进状态，1-有效跟进
     */
    private Integer followUpStatus;

    /**
     * 推送日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateDeserializer.class)
    private LocalDate pushDate;

    /**
     * 服务日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateDeserializer.class)
    private LocalDate serviceDate;

    /**
     * 统计日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateDeserializer.class)
    private LocalDate statisticsDate;

    /**
     * 创建日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YY_MM_DD_HH_MM_SS, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtils.YY_MM_DD_HH_MM_SS)
    private LocalDateTime createdAt;

    /**
     * 互联网医院类型 0：无  1：海南  2：桐庐
     */
    private Integer agencyId;

    /**
     * 所属互联网医院
     */
    private String agencyName;

    /**
     * 三方群聊Id
     */
    private String groupId;
}
