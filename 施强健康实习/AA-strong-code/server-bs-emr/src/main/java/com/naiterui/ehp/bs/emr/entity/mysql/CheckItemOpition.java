package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 检查单指标 选项表
 * </p>
 *
 * @author cf
 * @since 2022-03-21
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("check_item_opition")
public class CheckItemOpition extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 检查单选项
     */
    private String itemOption;

    /**
     * 指标id
     */
    private Long checklistItemId;

    /**
     * 排序
     */
    private Integer sort;

}
