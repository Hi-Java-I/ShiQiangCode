package com.drstrong.health.user.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description QueryPatientReq
 * @since 2025/8/28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueryPatientReq implements Serializable {

    private static final long serialVersionUID = -1L;

    private Long userId;

    private String name;

    private String phone;

}
