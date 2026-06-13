package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
* 商务代表-医生关系
*
* @author zzw
* @date 2022-04-21 19:31:02
*/
@Data
@TableName("bs_user_doctor")
public class BsUserDoctorEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
    * 主键ID
    */
    private Long id;

    /**
    * 医药代表ID
    */
    private Long businessId;

    /**
    * 医生ID
    */
    private Long doctorId;

    /**
    * 状态0:正常，1:禁用，2删除
    */
    private Integer udStatus;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人
    */
    private String createdBy;

    /**
    * 修改人
    */
    private String changedBy;

    /**
    * 修改时间
    */
    private Date changedAt;
}