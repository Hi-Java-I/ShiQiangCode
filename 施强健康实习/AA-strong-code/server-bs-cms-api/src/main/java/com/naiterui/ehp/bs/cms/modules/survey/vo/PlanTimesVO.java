package com.naiterui.ehp.bs.cms.modules.survey.vo;

import java.io.Serializable;

import lombok.Data;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/28 下午5:00
 * @since 1.0.0
 */
@Data
public class PlanTimesVO implements Serializable {
    private static final long serialVersionUID = 5321219923676928270L;
    /**
     * 计划ID
     */
    private Long planId;
    /**
     * 总次数
     */
    private Integer num;
}
