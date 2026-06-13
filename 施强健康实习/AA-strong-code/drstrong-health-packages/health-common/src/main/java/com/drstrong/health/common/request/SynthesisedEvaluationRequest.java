package com.drstrong.health.common.request;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * @author zzw
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SynthesisedEvaluationRequest extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -8920565332869108239L;


    /**
     * BD导出记录
     */
    public static final Integer BD_EVALUATION_EXPORT = 1;

    /**
     * 健管导出记录
     */
    public static final Integer DA_EVALUATION_EXPORT = 2;

    /**
     * 综合导出
     */
    public static final Integer SYNTHESISED_EVALUATION_EXPORT = 0;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 评价统计月份
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate statisticsDate;

    /**
     * bd姓名
     */
    private String bdUserName;

    /**
     * 健管姓名
     */
    private String daUserName;

    /**
     * 评价记录类型，0-系统创建 1-BD手动添加 2-健管手动添加
     */
    private Integer evaluationRecordType;

    /**
     * 评价记录导出，0-综合评价导出 1-BD评价导出 2-健管评价导出
     */
    private Integer exportType;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;
}
