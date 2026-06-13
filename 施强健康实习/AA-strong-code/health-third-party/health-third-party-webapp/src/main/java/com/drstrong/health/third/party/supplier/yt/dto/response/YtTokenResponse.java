package com.drstrong.health.third.party.supplier.yt.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/7/13 10:49
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("英特token信息的 响应值")
public class YtTokenResponse implements Serializable {

    private static final long serialVersionUID = 8529685551222071053L;

    private String token;

    private Integer expireTime;
}
