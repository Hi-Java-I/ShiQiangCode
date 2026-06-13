package com.drstrong.health.user.dto.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/21 20:35
 */
@Data
public class ContractSyncJobRequest implements Serializable {
    private static final long serialVersionUID = -3970612129360466646L;

    private List<Integer> contractStatusList;

    private List<String> templateCodeList;

    private Integer batchSize = 50;
}
