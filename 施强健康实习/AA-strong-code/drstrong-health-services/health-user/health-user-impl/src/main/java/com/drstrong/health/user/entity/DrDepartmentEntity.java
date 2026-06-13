package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * <p>
 * 医生部门数据字典，暂时没有管理后台，后续会增加管理。-周培培
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-09-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dr_department")
public class DrDepartmentEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 部门名称
     */
    private String name;

    /**
     * 父类ID,当为0时表示一级科室
     */
    private Integer parentId;

    /**
     * 是否有效
     */
    private Boolean available;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private LocalDateTime createdAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 版本号
     */
    private Integer version;

    /**
     * 排序字段
     */
    private Integer sort;


}
