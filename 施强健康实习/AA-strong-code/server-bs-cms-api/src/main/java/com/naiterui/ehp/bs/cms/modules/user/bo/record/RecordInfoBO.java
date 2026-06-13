package com.naiterui.ehp.bs.cms.modules.user.bo.record;

import lombok.Data;

import java.util.List;


/**
 * 备案信息
 */
@Data
public class RecordInfoBO implements java.io.Serializable {

    private static final long serialVersionUID = -4009139069767274285L;

    private Integer action;

    /**
     * 用户基础信息
     */
    private ReocrdUserBaseInfoBO userBaseInfo;

    /**
     * 用户简历附加信息
     */
    private RecordUserInfoBO userInfo;

    /**
     * 工作经历
     */
    private List<RecordWorkInfoBO> workInfos;

    /**
     * 聘任合同
     */
    private List<RecordWorkContractBO> workContracts;
}
