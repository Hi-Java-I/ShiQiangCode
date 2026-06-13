package com.drstrong.health.user.entity.criteria;

import com.drstrong.health.user.entity.UcUserContractEntity;
import lombok.Data;

import java.util.List;
import java.util.Set;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/20 22:27
 */
@Data
public class UcUserContractCriteria extends UcUserContractEntity {
    private Set<Long> ucUserIds;

    private Set<Integer> agencyIds;

    private List<Integer> contractStatusList;

    private List<String> templateCodeList;
}
