package com.naiterui.ehp.bs.cms.modules.user.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("record_work_info")
public class RecordWorkInfo extends BaseEntity implements java.io.Serializable {
    private static final long serialVersionUID = -6193235756705473716L;

    /**
     * 用户编号
     */
    private String userCode;

    /**
     * 开始日期
     */
    private Date startDate;

    /**
     * 结束日期
     */
    private Date endDate;

    /**
     * 单位名称
     */
    private String employer;

    /**
     * 技术职务
     */
    private String title;

    /**
     * 证明人
     */
    private String certifier;
}
