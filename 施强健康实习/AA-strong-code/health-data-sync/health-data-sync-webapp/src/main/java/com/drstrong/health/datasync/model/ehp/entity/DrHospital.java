package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_hospital")
public class DrHospital implements java.io.Serializable {

    private static final long serialVersionUID = 6759760183860799573L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;
    private Integer cityId;
    private String name;
    private Date createdAt;
    private String createdBy;
    private Date changedAt;
    private String changedBy;
    private String address;
    private String level;
    private String phone;
    /** 特色专科 */
    private String specDepartment;
    /** 主要设备 */
    private String equipment;
    /** 网址 */
    private String website;
    /** 乘车路线 */
    private String busRoute;

    /** 等级类型 */
    private Integer levelType = 0;

    /** 屏蔽状态 0：正常；1：屏蔽 */
    private Integer hide = 0;

    private Integer servicePackOn = 1;

}