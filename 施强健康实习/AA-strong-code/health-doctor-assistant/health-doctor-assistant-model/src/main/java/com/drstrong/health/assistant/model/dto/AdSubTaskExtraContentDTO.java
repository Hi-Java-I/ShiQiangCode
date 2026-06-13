package com.drstrong.health.assistant.model.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName AdSubTaskExtraContentDTO
 * @Description
 * @Author xuchenkang
 * @Date 2024/7/24 16:22
 */
@Data
public class AdSubTaskExtraContentDTO implements Serializable {
    private static final long serialVersionUID = 202407241623523523L;

    private String morningContent;

    private String afternoonContent;
}
