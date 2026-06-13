package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 满意度评价
 * </p>
 *
 * @author zzw
 * @since 2023-02-08
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class DaSatisfactionEvaluation implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 患者名
     */
    private String patientName;

    /**
     * 患者用户中心id
     */
    private Long ucPatientId;

    /**
     * 评价状态：0待评价、1已评价、2已失效
     */
    private Integer evaluateStatus;

    /**
     * 评价结果
     */
    private Integer evaluateResult;

    /**
     * 评价时间
     */
    private Date evaluateTime;


    /**
     * 处理开始时间
     */
    private Date beginTime;

    /**
     * 处理结束时间
     */
    private Date endTime;

    /**
     * 推送类型：0-正常推送 1-系统推送
     */
    private Integer pushType;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;


}
