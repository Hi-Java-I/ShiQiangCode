package com.drstrong.health.assistant.bo;


import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LeTaoScheduleCountBO {

    /**
     * 用户中心id
     */
    private Long userId;

    /**
     * erpId
     */
    private String erpId;

    /**
     * 日程数量
     */
    private Integer unReadNo;
}
