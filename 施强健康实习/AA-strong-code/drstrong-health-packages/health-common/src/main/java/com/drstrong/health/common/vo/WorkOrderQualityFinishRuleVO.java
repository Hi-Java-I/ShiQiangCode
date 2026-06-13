package com.drstrong.health.common.vo;

import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @Author Zan
 * @Create 2024/11/18 14:18
 * @ClassName: WorkOrderQualityFinishRuleVO
 * @Description : 质检规则VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class WorkOrderQualityFinishRuleVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 计算规则配置Code
     */
    private String calculateConfigCode;

    /**
     * 规则名称（存策略类，驼峰，保持config一致）
     */
    private String finishRuleName;

    /**
     * 规则详情（例如：IM触达 %s 次，用于拼接字符串）
     */
    private String finishRuleDetail;

    /**
     * 规则抓取时间，往前多少秒，0的话就以当前时间和处理工单时间
     */
    private Integer finishRuleBeforeTime;

    /**
     * 规则限制，例如存储2，就是需要两条记录才可以成功触达
     */
    private Integer finishRuleLimit;

    /**
     * 操作人
     */
    private Long operatorId;

    /**
     * 操作人类型
     */
    private Long operatorRule;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 修改时间
     */
    private LocalDateTime changedAt;
    /**
     * 修改人
     */
    private Long changedBy;
    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
