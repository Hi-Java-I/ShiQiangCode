package com.drstrong.health.common.request;

import lombok.Data;

import java.util.List;

/**
 * @Author zth
 * @Date 2025/03/12/11:44
 */
@Data
public class DpaDictRequest {
    private Long id;
    private List<Long> ids;
    private String type;

}
