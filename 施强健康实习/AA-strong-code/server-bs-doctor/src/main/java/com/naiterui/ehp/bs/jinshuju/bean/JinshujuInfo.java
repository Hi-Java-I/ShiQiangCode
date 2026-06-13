package com.naiterui.ehp.bs.jinshuju.bean;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 金数据表单信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JinshujuInfo {

    /**
     * 金数据账号标识
     */
    private String uid;
    /**
     * 表单ID
     */
    private String formId;
    /**
     * 表单名称
     */
    private String formName;
    /**
     * 金数据表单结果序号（金数据唯一标识）
     */
    private String serialNumber;
    /**
     * 业务标识
     */
    private String bizId;
    /**
     * 用户微信openId
     */
    private String openId;
    /**
     * 表单问题和答案
     */
    private List<JinshujuQA> qaList;
    /**
     * 创建时间
     */
    private Date createTime;
}
