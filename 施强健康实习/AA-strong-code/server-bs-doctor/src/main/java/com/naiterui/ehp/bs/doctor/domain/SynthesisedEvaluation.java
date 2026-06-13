package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.TableId;

import java.time.LocalDateTime;
import java.io.Serializable;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.*;
import lombok.experimental.Accessors;

/**
 * <p>
 * 医生综合评价
 * </p>
 *
 * @author zhangzhenwu
 * @since 2023-10-16
 */
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "dr_synthesised_evaluation", autoResultMap = true)
public class SynthesisedEvaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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
     * bd用户中心id
     */
    private Long bdUcId;

    /**
     * 健管用户中心id
     */
    private Long daUcId;

    /**
     * 评价分数,json存储
     */
    @TableField(value = "evaluation_score_info", typeHandler = JacksonTypeHandler.class)
    private EvaluationScoreInfo evaluationScoreInfo;

    /**
     * 统计日期: yyyy-mm-dd
     */
    private LocalDate statisticsDate;

    /**
     * 评价记录类型，0-系统创建 1-BD手动添加 2-健管手动添加
     */
    private Integer evaluationRecordType;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 更新时间
     */
    private LocalDateTime changedAt;

    /**
     * 更新人
     */
    private Long changedBy;

    /**
     * 0正常 1删除
     */
    private Boolean delFlag;

    /**
     * 乐观锁
     */
    private Integer version;

    @AllArgsConstructor
    @Data
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    @ApiModel("评价分数信息")
    public static class EvaluationScoreInfo implements Serializable {

        private static final long serialVersionUID = -3094455752656595304L;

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

        public EvaluationScoreInfo() {
            this.patientEvaluationScore = BigDecimal.ZERO;
            this.bdEvaluationScore = 0;
            this.daEvaluationScore = 0;
            this.platformEvaluationScore = 0;
            this.synthesisedEvaluationScore = BigDecimal.ZERO;
        }

        public EvaluationScoreInfo(Integer score, Integer type) {
            this.bdEvaluationScore = (type == 1) ? score : 0;
            this.daEvaluationScore = (type == 2) ? score : 0;
            this.patientEvaluationScore = BigDecimal.ZERO;
            this.platformEvaluationScore = 0;
            this.synthesisedEvaluationScore = BigDecimal.ZERO;
        }
    }
}
