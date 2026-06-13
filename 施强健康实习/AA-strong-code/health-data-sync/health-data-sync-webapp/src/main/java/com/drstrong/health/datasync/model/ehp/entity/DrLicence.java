package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("dr_licence")
public class DrLicence implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 医生ID
     */
    private Long doctorId;

    /**
     * 文件类型1:个人照片,2:工作证,3:职业资格证,4:身份证,5:职称证书
     */
    private Integer type;

    /**
     * 证件子类型 0 默认值 41 大陆身份证 42 港澳台身份证
     */
    private Integer subType = 0;

    /**
     * 证件版本，0无版本信息，1新版，2旧版
     */
    private int versionType;

    /**
     * 证件编号
     */
    private String number;

    /**
     * 文件相对路径，如果有多张图逗号分隔，顺序：正，反；照片页，信息页
     */
    private String url;

    private Date createdAt;

    private String createdBy;

    private Date changedAt;

    private String changedBy;

    private Integer version;

    private Date validStartTime;

    private Date validEndTime;

}