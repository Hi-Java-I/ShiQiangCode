package com.naiterui.ehp.bs.doctor.dto;


import com.drstrong.health.common.enums.FeedbackTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.doctor.domain.BaseEntity;
import lombok.Data;

import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

import static javax.persistence.GenerationType.IDENTITY;


@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class FeedbackDTO extends BaseEntity implements Serializable {


    /**
     * 用户id
     */
    private Long userId;

    /**
     * 用户名称
     */
    private String userName;

    /**
     * 反馈类型: 1 功能建议 2 闪退卡顿 3 其他
     * @see FeedbackTypeEnum
     */
    private Integer feedbackType;


    /**
     * 反馈详情
     */
    private String feedbackDetail;

    /**
     *  图片地址
     */
    private String picUrls;

    /**
     * 联系手机号
     */
    private String phone;

    /**
     * 来源 0:患者APP,1:医生APP,2:患者微信
     */
    private Integer source;

    /**
     *  日志 例如机型，版本号等
     */
    private String logs;

    /**
     * 反馈来源
     */
    private Integer feedbackSubSource;

    /**
     * 项目编码
     */
    private String projectCode;



}
