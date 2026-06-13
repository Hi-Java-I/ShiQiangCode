package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/6/15
 * @Description:
 */
@Data
public class ResponseBase {
    //200成功
    private String code;
    //消息
    private ResponseBaseBody body;
}