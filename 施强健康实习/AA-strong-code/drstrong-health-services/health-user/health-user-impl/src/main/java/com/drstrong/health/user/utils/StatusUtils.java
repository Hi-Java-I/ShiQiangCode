package com.drstrong.health.user.utils;

import com.drstrong.health.finance.model.response.AuditStatusResponse;
import com.drstrong.health.third.party.enums.LinLongBizEnum;
import com.drstrong.health.third.party.model.tax.linlong.response.BizStatusModel;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/9/21
 */
@Component
public class StatusUtils {

    /**
     * 是否全部成功判断
     */
    public boolean isAllSuccess(List<BizStatusModel> bizResult) {
        return bizResult.stream().allMatch(x -> LinLongBizEnum.isSuccessBusinessLoad(x.getCode()));
    }

    public boolean isIng(List<BizStatusModel> bizResult) {
        return bizResult.stream().anyMatch(x -> LinLongBizEnum.isStrongIng(x.getCode()));
    }

    public boolean isAuditSuccess(List<AuditStatusResponse> response) {
        return response.stream().allMatch(x -> LinLongBizEnum.isSuccessBusinessLoad(x.getAuditStatus()));
    }
}
