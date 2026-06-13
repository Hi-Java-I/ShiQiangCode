package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * @ClassName: AgencyEntity
 * @Author:fant
 * @Description: 互联网备案机构基础表
 * @Date:Create in 15:26 2022/9/20
 * @version: v1.0临税
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cms_record_agency")
public class AgencyEntity  implements Serializable {

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 医院名
     */
    private String name;

    /**
     * 优先级，默认为0，最低优先级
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

    private Integer version;
}
