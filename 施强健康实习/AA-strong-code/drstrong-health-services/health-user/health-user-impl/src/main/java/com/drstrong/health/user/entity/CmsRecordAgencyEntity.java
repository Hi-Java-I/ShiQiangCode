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
 * 互联网备案机构基础表
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-10-13
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cms_record_agency")
public class CmsRecordAgencyEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 医院名
     */
    private String name;

    /**
     * 优先级，默认为0，最低优先级，
     */
    private Integer level;

    /**
     * 关联实体医院
     */
    private String physicalHospital;

    /**
     * 关联实体医院地址
     */
    private String physicalHospitalAddress;

    /**
     * 创建人
     */
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private LocalDateTime changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 数据库锁
     */
    private Integer version;


}
