package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Table;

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
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "dr_survey")
@TableName("dr_survey")
public class Survey extends BaseEntity {
	/**
	 * 随访量表类型：老问卷（金数据）
	 */
	public static final Integer TYPE_OLD = 0;
	/**
	 * 随访量表类型：新问卷
	 */
	public static final Integer TYPE_NEW = 1;
	
	/**
	 * 发送方式：手动
	 */
	public static final Integer SEND_METHOD_MANUAL = 0;

	/**
     * 随访量表名称
     */
    @Column(name = "name")
    private String name;
    /**
     * 问卷地址
     */
    @Column(name = "url")
    private String url;
    /**
     * 随访量表类型：0-老问题，1-新问卷
     */
    @Column(name = "type")
    private Integer type;
    /**
     * 发送方式：0-手动，非0-自动：发送日偏移值
     */
    @Column(name = "send_method")
    private Integer sendMethod;
    /**
     * 随访量表说明
     */
    @Column(name = "description")
    private String description;
    /**
     * 温馨提醒
     */
    @Column(name = "warm_reminder")
    private String warmReminder;
    /**
     * 是否有效
     */
    @Column(name = "available")
    private Boolean available;

    /**
     * 0:普通量表 1-图片量表
     */
    @Column(name = "survey_shape")
    private Integer surveyShape;


    /**
     * 0:普通量表 1-临观量表
     */
    @Column(name = "clinical_flag")
    private Integer clinicalFlag;

    @Column(name = "sort")
    private Integer sort;

}
