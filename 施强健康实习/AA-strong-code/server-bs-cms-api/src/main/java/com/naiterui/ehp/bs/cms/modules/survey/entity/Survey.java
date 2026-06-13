package com.naiterui.ehp.bs.cms.modules.survey.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <pre>
 * 问卷基础数据表
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:24
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_survey")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Survey extends BaseEntity {
    private static final long serialVersionUID = 6199055721604964351L;

    /**
	 * 问卷类型：老问卷（金数据）
	 */
	public static final Integer TYPE_OLD = 0;
	/**
	 * 问卷类型：新问卷
	 */
	public static final Integer TYPE_NEW = 1;
	
    /**
	 * 发送方式：0-手动
	 */
	public static final Integer SEND_METHOD_MANUAL = 0;
	
    private Long id;
    private String name;
    private String url;
    /**
     * 问卷类型：0-老问卷，1-新问卷
     */
    private Integer type;
    /**
     * 发送方式：0手动，非0-自动：发送日偏移
     */
    private Integer sendMethod;
    /**
     * 随访量表说明
     */
    private String description;
    /**
     * 温馨提醒
     */
    private String warmReminder;
    
    private Boolean available;

    /**
     * 0-普通量表 1-临观量表
     */
    private Integer clinicalFlag;
}
