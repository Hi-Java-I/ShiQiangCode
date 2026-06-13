package com.drstrong.health.common.vo.evaluation;

import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.utils.JsonUtils;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @author zhangzhenwu
 */
@Data
public class SynthesisedEvaluationVO implements Serializable {

    private static final long serialVersionUID = -256813091777745546L;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 患者评价分数
     */
    private BigDecimal patientEvaluationScore;

    /**
     * BD评价分数
     */
    private Integer bdEvaluationScore;

    /**
     * 健管评价分数
     */
    private Integer daEvaluationScore;

    /**
     * 平台附加分数
     */
    private Integer platformEvaluationScore;

    /**
     * 综合评价分数
     */
    private BigDecimal synthesisedEvaluationScore;

    /**
     * 评价记录类型，0-系统创建 1-BD手动添加 2-健管手动添加
     */
    private Integer evaluationRecordType;

    /**
     * bd姓名
     */
    private String bdUserName;

    /**
     * 健管姓名
     */
    private String daUserName;

    /**
     * 统计日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateDeserializer.class)
    @JsonFormat(pattern = DateUtils.YYYY_MM_DD, timezone = "GMT+8")
    @DateTimeFormat(pattern = DateUtils.YYYY_MM_DD)
    private LocalDate statisticsDate;

    /**
     * 评价月份
     */
    private String evaluationMonth;

    /**
     * 健管用户中心id
     */
    private Long daUcId;

    /**
     * bd用户中心id
     */
    private Long bdUcId;

    /**
     * 创建日期
     */
    @JsonDeserialize(using = JsonUtils.LocalDateTimeDeserializer.class)
    @JsonFormat(pattern = DateUtils.YY_MM_DD_HH_MM_SS, timezone = "GMT+8")
    private LocalDateTime createdAt;
}
