package com.drstrong.health.common.vo.team;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.DateTypeEnum;
import com.google.common.collect.Lists;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/3/10
 */
@Data
@ApiModel("团队数据入参")
public class TeamDataRequest {

    @ApiModelProperty(value = "参考枚举类：com.drstrong.health.common.enums.DataTypeEnum 新枚举：101-患者数 102-问诊数 103-处方数 104-问卷收集数 105-复诊预约数 106-服务患者数 107-案例分享数")
    private Integer dataType = 0;

    @ApiModelProperty(value = "时间类型 0:自定义 1：今日(默认)，2：昨日，3：本周，4：上周，5：本月，6：上月 10：累计  参考枚举类 com.drstrong.health.common.enums.DateTypeEnum")
    private Integer dateType = 1;

    @ApiModelProperty("统计类型：1-日 2-周 3-月 4-累计")
    private List<Integer> statTypes;

    public void setStatTypeByDateType() {
        if (CollectionUtil.isNotEmpty(statTypes)) {
            return;
        }

        DateTypeEnum dateTypeEnum = DateTypeEnum.getByValue(dateType);
        if (dateTypeEnum == null) {
            this.statTypes = Lists.newArrayList(1);
            return;
        }
        switch (dateTypeEnum) {
            case THIS_WEEK:
            case LAST_WEEK:
                this.statTypes = Lists.newArrayList(2);
                break;
            case THIS_MONTH:
            case LAST_MONTH:
                this.statTypes = Lists.newArrayList(3);
                break;
            case ALL:
                this.statTypes = Lists.newArrayList(4);
                break;
            default:
                this.statTypes = Lists.newArrayList(1);
                break;
        }

    }

}
