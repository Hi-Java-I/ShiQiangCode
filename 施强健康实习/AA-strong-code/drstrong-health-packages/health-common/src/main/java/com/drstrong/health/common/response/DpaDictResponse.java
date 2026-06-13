package com.drstrong.health.common.response;

import lombok.Data;

/**
 * @Author zth
 * @Date 2025/03/12/11:43
 */
@Data
public class DpaDictResponse {
    private Long id;
    private Long parentId;
    private String name;
    private String type;
    private String code;
}
