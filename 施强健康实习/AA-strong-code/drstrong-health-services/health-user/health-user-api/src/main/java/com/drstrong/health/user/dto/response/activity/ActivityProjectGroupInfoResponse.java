package com.drstrong.health.user.dto.response.activity;

import lombok.Data;
import org.springframework.boot.context.properties.bind.DefaultValue;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @ClassName ActivityProjectDoctorPatientInfoResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/16 16:41
 */
@Data
public class ActivityProjectGroupInfoResponse {

    /**
     * 名称
     */
    private String name;
    /**
     * 项目
     */
    private String projectCode;
    /**
     * 页码
     */
    private Integer pageNum = 1;
    /**
     * 页面
     */
    private Integer pageSize = 999;
}
