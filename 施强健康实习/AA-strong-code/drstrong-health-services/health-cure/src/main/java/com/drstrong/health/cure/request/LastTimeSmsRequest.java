package com.drstrong.health.cure.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/27 19:18
 * @ClassName: LastTimeSmsRequest
 * @Description : TODO 请用一句话描述一下
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LastTimeSmsRequest {

    private Long consultId;
}
