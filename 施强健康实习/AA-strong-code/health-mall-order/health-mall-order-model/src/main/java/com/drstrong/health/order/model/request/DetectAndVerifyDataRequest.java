package com.drstrong.health.order.model.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.util.List;

/**
 * @Author andy
 * @CDate 2024/11/26
 */
@Data
public class DetectAndVerifyDataRequest {

    private List<String> orderSns;

    private List<String> parentOrderSns;

    private Integer orderType;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String endTime;

    /**
     * 时间跨度
     */
    private Integer timeSpan;

    /**
     * 数据范围 0:全部 1:购买 2:退款
     */
    private Integer dateSpan = 0;

}