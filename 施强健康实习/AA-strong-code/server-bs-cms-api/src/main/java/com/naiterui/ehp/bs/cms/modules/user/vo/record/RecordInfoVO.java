package com.naiterui.ehp.bs.cms.modules.user.vo.record;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.naiterui.ehp.bs.cms.modules.user.request.AuditRecordRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 备案信息
 *
 * @author guoyongxiang
 * @date 2020/2/17 15:18
 * @since 1.0.0
 */
@Data
@JsonInclude(JsonInclude.Include.ALWAYS)
public class RecordInfoVO implements java.io.Serializable {

    private static final long serialVersionUID = 6021407355242122011L;

    private Integer action;

    private RecordHospitalVO hospitalInfo;

    /**
     * 操作动作-提交备案
     */
    public static final Integer ACTION_APPLY_RECORD = 1;

    /**
     * 海南同意备案
     */
    public static final Integer ACTION_AGREE_RECORD = 2;

    /**
     * 桐庐同意备案
     */
    public static final Integer ACTION_TONGLU_AGREE_RECORD = 3;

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
    private ReocrdUserBaseInfoVO userBaseInfo;

    /**
     * 用户简历附加信息
     */
    private RecordUserInfoVO userInfo;

    /**
     * 工作经历
     */
    private List<RecordWorkInfoVO> workInfos;

    /**
     * 聘任合同
     */
    private List<RecordWorkContractVO> workContracts;

    /**
     * 审核入参
     */
    private AuditRecordRequest auditRecord;


    @ApiModelProperty(value = "修改信息集合")
    private List<String> updateInformation;
}
