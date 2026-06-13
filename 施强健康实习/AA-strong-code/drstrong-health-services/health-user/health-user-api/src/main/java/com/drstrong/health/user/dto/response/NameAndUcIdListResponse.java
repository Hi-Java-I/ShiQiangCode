package com.drstrong.health.user.dto.response;

import lombok.Data;

import java.util.List;

/**
 * @ClassName NameAndUcIdListResponse
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/20 11:19
 */
@Data
public class NameAndUcIdListResponse {

    private String name;

    private List<Long> ucIdList;
}
