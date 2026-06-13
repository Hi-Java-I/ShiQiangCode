package com.naiterui.ehp.bs.cms.modules.represent.feign.response;

import lombok.Data;
import java.io.Serializable;
import java.util.List;

/**
 * @author aliangstory
 */
@Data
public class StaffInfoResponse implements Serializable {

    /**
     * 接口调用是否成功
     */
    public boolean success;

    /**
     * 消息码
     */
    private String code;

    /**
     * 响应的消息文本
     */
    private String message;

    /**
     * 返回的数据信息
     */
    private List<StaffDetailInfo> data;
}
