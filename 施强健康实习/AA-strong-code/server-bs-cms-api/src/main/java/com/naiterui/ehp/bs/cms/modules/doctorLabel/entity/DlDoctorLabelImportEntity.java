package com.naiterui.ehp.bs.cms.modules.doctorLabel.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.YesNoEnum;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/3/20 20:14
 */
@Data
@TableName("dl_doctor_label_import")
public class DlDoctorLabelImportEntity implements Serializable {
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

    private String doctorPhone;

    private String hospitalName;


    private String excelBatchId;

    private Integer checkType;

    private String checkResult;

    private Integer importResult;

    private String errorResult;
    /**
     * 操作人茴茴id
     */
    private String changedBy;


    private Date changedAt;

    /**
     * 操作人姓名
     */
    private String createdBy;


    private Date createdAt;

    private Integer lineId;
    
    @TableField(exist = false)
    private String importResultStr;

    public String getImportResultStr() {
        return YesNoEnum.isYes(importResult) ? "已导入" : "导入失败";
    }
}
