package com.naiterui.ehp.bs.recommend.service.strategy.ai.verification;

import com.naiterui.ehp.bs.recommend.bo.ai.AiCheckPreVerificationBO;

/**
 * @ClassName IAiPreVerificationStrategy
 * @Description
 * @Author xuchenkang
 * @Date 2025/10/17 9:41
 */
public interface IAiPreVerificationStrategy {

    /**
     * 处理校验，返回 Boolean（通过返回TRUE，不通过FALSE）
     */
    Boolean checkPreVerification(AiCheckPreVerificationBO bo);
}
