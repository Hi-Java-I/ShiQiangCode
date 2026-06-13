package com.naiterui.ehp.bs.cms.modules.doctorLabel.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableId;
import java.io.Serializable;
import lombok.Data;

/**
 * <p>
 * 医生标签历史表
 * </p>
 *
 * @author liping
 * @since 2022-01-13
 */
@Data
@TableName("dl_doctor_label_history")
public class DlDoctorLabelHistoryEntity implements Serializable {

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
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生姓名
     */
    private String doctorName;

    /**
     * 操作：1-新增，2-修改，3-删除
     */
    private Integer operation;

    /**
     * 操作时间
     */
    private Date operatedAt;

    /**
     * 操作人茴茴id
     */
    private String operatedById;

    /**
     * 操作人姓名
     */
    private String operatedByName;

}
