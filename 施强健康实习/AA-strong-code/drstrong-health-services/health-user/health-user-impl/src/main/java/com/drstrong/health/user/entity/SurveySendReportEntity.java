package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 随访量表推送统计表
 * </p>
 *
 * @author zkp
 * @since 2021-09-06
 */
@Data
@TableName("dr_survey_send_report")
public class SurveySendReportEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 随访量表ID
     */
    private Long surveyId;

    /**
     * 发送记录数
     */
    private Integer sendCount;

    /**
     * 已提交记录数
     */
    private Integer submitCount;

    /**
     * 已指导记录数
     */
    private Integer guideCount;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 锁
     */
    private Integer version;


}
