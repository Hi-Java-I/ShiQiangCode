package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 检查项值
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("checklist_item_value")
public class ChecklistItemValue extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查单主表checklist   id 
     */
    private Long checklistId;

    /**
     * 检查单类型 
     */
    private Integer checklistType;


    /**
     * 检查指标id
     */
    private Long itemId;


    /**
     * 检查指标值
     */
    private String itemValue;

    /**
     * 检查指标值 下标
     */
    private Integer itemSort;

}
