package com.drstrong.health.user.dto.request.contract;

import lombok.Data;

import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/8/17
 */
@Data
public class PushFaceBacklogRequest {

    private List<Long> ucDoctorId;

    private List<String> contractNoList;

    private Date starTime;

    private Date endTime;

    private String remark;

}
