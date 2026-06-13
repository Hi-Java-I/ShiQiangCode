package com.drstrong.health.third.party.wanliniu.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description WanLiNiuZbResult
 * @since 2025/7/7
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WanLiNiuResult<T> implements Serializable {

    private static final long serialVersionUID = -1L;

    private String code;

    private String message;

    private List<T> data;

    private Class<T> claszz;

}
