package com.drstrong.health.order.model.bo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @description: 物流轨迹
 * @author: Mars
 * @date: 2021/12/29 10:31
 */
@Accessors(chain = true)
@Data
public class LogisticsTraceLogBO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date time;

    /**
     * 地址
     */
    private String address;

    /**
     * 操作内容
     */
    private String content;

    /**
     * 快递状态码
     */
    private String code;
}
