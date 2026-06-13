package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 检查单对应检查指标
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("checklist_item")
public class ChecklistItem extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查录入指标
     */
    private String checklistItem;

    /**
     * 检查表单类型 1  xx检查单
     */
    private Long checklistType;

    /**
     * 录入指标类型 1  填空  2 单选 3 时间框 4 多选
     */
    private Integer checklistItemType;

    /**
     * 是否必填 0  否 1是
     */
    private Boolean requiredFlag;

    /**
     * 指标单位
     */
    private String itemUnit;

    /**
     * 指标排序
     */
    private Integer sort;
}
