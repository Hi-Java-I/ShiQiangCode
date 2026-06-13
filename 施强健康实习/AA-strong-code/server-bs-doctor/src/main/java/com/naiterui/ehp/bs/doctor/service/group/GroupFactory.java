package com.naiterui.ehp.bs.doctor.service.group;

import com.drstrong.health.common.enums.AccountTypeEnum;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author liping
 * @since 2023/6/1
 */
@Component
public class GroupFactory {

    @Resource(name = "doctorGroupServiceImpl")
    private IGroupSerivce doctorGroupServiceImpl;

    @Resource(name = "assistantGroupServiceImpl")
    private IGroupSerivce assistantGroupServiceImpl;

    public IGroupSerivce getGroupServiceByAccountType(Integer accountType) {
        if (AccountTypeEnum.isDoctor(accountType)) {
            return doctorGroupServiceImpl;
        } else if (AccountTypeEnum.isAssistant(accountType)) {
            return assistantGroupServiceImpl;
        } else {
            throw new UnsupportedOperationException("不支持该类型的角色操作");
        }
    }

}
