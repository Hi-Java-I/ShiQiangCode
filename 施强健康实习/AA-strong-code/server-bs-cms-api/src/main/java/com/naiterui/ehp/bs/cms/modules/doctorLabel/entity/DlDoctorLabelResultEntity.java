package com.naiterui.ehp.bs.cms.modules.doctorLabel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 医生-标签表
 * </p>
 *
 * @author liping
 * @since 2022-01-13
 */
@Data
@TableName("dl_doctor_label_result")
public class DlDoctorLabelResultEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 标签id
     */
    private String labelId;

    /**
     * 标签类型：0 系统标签， 1 自定义标签
     */
    private Integer labelType;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId = 0L;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName = "";

    /**
     * 医生手机号
     */
    private String doctorPhone = "";

    /**
     * 获得标签日期: 2021-07-21
     */
    private Date labelDate;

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
