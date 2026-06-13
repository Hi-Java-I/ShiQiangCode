package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * <p>
 * 分享病例明细项
 * </p>
 *
 * @author lx
 * @since 2023-03-23
 */
@Data
@TableName("share_disease_case_item")
public class ShareDiseaseCaseItem implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分享病例id
     */
    private Long shareDiseaseCaseId;

    /**
     * 病例明细项类型：1线上病例、2线下病例、3中药处方、4西药处方、5线下处方、6健康辅助方、7随访量表、8检查表单、9沟通小结、10量表、11联合处方
     */
    private Integer itemType;

    /**
     * 病例明细项id
     */
    private String itemId;

    /**
     * 病例明细项数据信息
     */
    private String itemData;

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

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;

}
