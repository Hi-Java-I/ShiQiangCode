package com.drstrong.health.cure.dto;

import lombok.Data;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/9/19 13:58
 * @ClassName: InvalidCureBacklogDTO
 * @Description : 失效复诊待办DTO类
 */
@Data
public class InvalidCureBacklogDTO {

    private String param;

    private List<Long> ucPatientIdList;
}
