package com.naiterui.ehp.bs.doctor.dto.activity;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName ActivityMindBodyDTO
 * @Description
 * @Author xuchenkang
 * @Date 2025/4/16 15:25
 */
@Data
public class ActivityMindBodyDTO implements Serializable {
    private static final long serialVersionUID = 202504161525523523L;
    private String phoneNum;
    private Long repId;
    private String projectCode;
}
