package com.naiterui.ehp.bs.cms.modules.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("record_work_contract")
public class RecordWorkContract extends BaseEntity implements java.io.Serializable {
    private static final long serialVersionUID = 3827405187097234820L;

    /**
     * 用户编号
     */
    private String userCode;

    /**
     * 文件相对路径
     */
    private String url;
}
