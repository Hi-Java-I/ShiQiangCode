package com.drstrong.health.common.vo.combination;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.vo.prescription.UsageDosageVO;
import com.drstrong.health.common.vo.recom.UsageDetailDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/1/14 9:39
 * @ClassName: CombinationUsageDosageVO
 * @Description : 组合方用法用量VO类
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CombinationUsageDosageVO {

    @ApiModelProperty("协定方用法用量")
    private UsageDosageVO usageDosage;

    @ApiModelProperty("药品用法用量")
    private UsageDetailDTO medicineUsageDetail;

    @ApiModelProperty("用法拼接str")
    private String usageInfo;

    public String getUsageInfo() {
        if (StrUtil.isEmpty(this.usageInfo)) {
            return CharSequenceUtil.EMPTY;
        }
        return usageInfo.replace("周期", "疗程");
    }
}
