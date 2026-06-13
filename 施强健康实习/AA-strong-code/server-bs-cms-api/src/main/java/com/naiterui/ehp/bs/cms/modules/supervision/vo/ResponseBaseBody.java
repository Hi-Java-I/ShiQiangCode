package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/6/15
 * @Description:
 */
@Data
public class ResponseBaseBody {
    //消息代码
    private String msgCode;
    //消息
    private String msg;
    //是否成功
    private Boolean success;
}