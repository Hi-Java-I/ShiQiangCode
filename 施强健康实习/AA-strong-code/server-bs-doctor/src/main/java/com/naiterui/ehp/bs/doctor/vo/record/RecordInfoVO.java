package com.naiterui.ehp.bs.doctor.vo.record;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

/**
 * 备案信息
 * @author guoyongxiang
 * @date 2020/2/17 15:18
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class RecordInfoVO {

    /**
     * 操作动作-暂存 {@value}
     */
    public static final Integer ACTION_TEMP_SAVE = 0;
    
    /**
     * 操作动作-提交备案 {@value}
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
     * 操作动作(0:资料修改, 1:修改并提交备案平台,2海南同意备案,3桐庐同意备案)
     */
    private Integer action;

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
}
