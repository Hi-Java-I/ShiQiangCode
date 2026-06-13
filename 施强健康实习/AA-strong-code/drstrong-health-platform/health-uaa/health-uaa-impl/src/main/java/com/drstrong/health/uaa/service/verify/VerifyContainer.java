package com.drstrong.health.uaa.service.verify;

import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;

import java.util.LinkedList;
import java.util.List;

/**
 * 登录校验容器
 */
public class VerifyContainer {
    private List<IVerify> verifyList;

    public VerifyContainer() {
        verifyList = new LinkedList<>();
    }
    // 链式调用
    public VerifyContainer addStrategy(IVerify verify) {
        verifyList.add(verify);
        return this;
    }

    public void removeAll() {
        verifyList.clear();
    }

    public int size() {
        return verifyList.size();
    }

    public IBaseResult exec() {
        return verifyList.stream().map(IVerify::exec).filter(ResultStatus::isFailed).findFirst().orElse(ResultStatus.SUCCESS);
    }
}
