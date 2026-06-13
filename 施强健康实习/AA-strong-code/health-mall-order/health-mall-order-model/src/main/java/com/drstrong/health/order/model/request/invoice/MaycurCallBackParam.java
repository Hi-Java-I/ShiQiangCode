package com.drstrong.health.order.model.request.invoice;

import lombok.Data;

import java.io.Serializable;

@Data
public class MaycurCallBackParam implements Serializable {


    private static final long serialVersionUID = -4986740239326707770L;

    /**
     * 回调的参数（主要获取这里的参数）
     */
    private BizData bizData;

    /**
     * 企业编码
     */
    private String entCode;

    /**
     * 单据小类编码，企业自定义
     */
    @Deprecated
    private String formSubTypeCode;

    /**
     * 表单类型
     */
    private String formType;

    /**
     * 回调类型
     */
    private String serviceType;

    private boolean skipTask;

    /**
     * 提交人
     */
    private String submitter;

    /**
     * 提交人姓名
     */
    private String submitterName;
}
