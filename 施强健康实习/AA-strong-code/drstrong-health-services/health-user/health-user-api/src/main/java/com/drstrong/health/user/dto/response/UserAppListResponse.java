package com.drstrong.health.user.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/19 19:26
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserAppListResponse implements Serializable {

    private Integer appLevel;

    private List<UserAppInformationResponse> userAppInformationResponseList;
}
