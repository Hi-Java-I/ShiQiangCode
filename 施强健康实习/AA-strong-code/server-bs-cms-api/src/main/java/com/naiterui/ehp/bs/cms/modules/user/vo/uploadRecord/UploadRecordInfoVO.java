package com.naiterui.ehp.bs.cms.modules.user.vo.uploadRecord;

import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordHospitalVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.record.RecordUserInfoVO;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/6/28
 * @Description:
 */
@Data
public class UploadRecordInfoVO implements Serializable{
    private static final long serialVersionUID = 6021407355242122011L;

    private Integer action;

    private RecordHospitalVO hospitalInfo;

    /**
     * 操作动作-提交备案
     */
    public static final Integer ACTION_APPLY_RECORD = 1;

    /**
     * 用户类别为医生
     */
    public static final Integer USER_TYPE_D = 1;

    /**
     * 健康未知
     */
    public static final String HEALTH_UNKNOWN = "未知";
    /**
     * 学历未知
     */
    public static final Integer EDUCATION_UNKNOWN = 8;

    /**
     * 备案平台审核状态 我司通过 6备案提交中
     */
    public static final Integer STATUS_SUBMITT = 6;

    /**
     * 用户基础信息
     */
    private UploadReocrdUserBaseInfoVO userBaseInfo;

    /**
     * 用户简历附加信息
     */
    private RecordUserInfoVO userInfo;
}