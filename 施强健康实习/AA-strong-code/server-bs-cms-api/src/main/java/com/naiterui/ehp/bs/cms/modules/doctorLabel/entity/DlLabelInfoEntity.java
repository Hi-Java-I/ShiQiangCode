package com.naiterui.ehp.bs.cms.modules.doctorLabel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 标签表
 * </p>
 *
 * @author liping
 * @since 2022-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dl_label_info")
public class DlLabelInfoEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 标签id：标签类型-主键
     */
    private String labelId;

    /**
     * 标签模板，对应枚举值
     * @see com.naiterui.ehp.bs.cms.common.enums.LabelEnum.DoctorLabelEnum
     *
     */
    private Integer labelTemplate;

    /**
     * 标签名
     */
    private String labelName;

    /**
     * 标签定义
     */
    private String labelDefinition;

    /**
     * 标签类型：0 系统标签， 1 自定义标签
     */
    private Integer labelType;

    /**
     * 标签可见：1 CMS， 2 销售端
     */
    private String labelVisible;

    /**
     * 标签状态：0 正常， 1 禁用
     */
    private Integer labelStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

}
