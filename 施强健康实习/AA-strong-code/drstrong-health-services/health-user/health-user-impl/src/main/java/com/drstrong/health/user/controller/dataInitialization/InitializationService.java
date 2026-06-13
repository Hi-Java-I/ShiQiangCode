package com.drstrong.health.user.controller.dataInitialization;

import com.drstrong.health.common.model.Result;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2022/3/22
 */
public interface InitializationService {

    Result<Void> initialization(String tableName);
}
