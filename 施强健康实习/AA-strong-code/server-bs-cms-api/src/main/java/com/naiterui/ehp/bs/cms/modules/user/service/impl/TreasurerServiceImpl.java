package com.naiterui.ehp.bs.cms.modules.user.service.impl;

import cn.hutool.core.util.StrUtil;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.user.remote.TreasurerRemotePlus;
import com.naiterui.ehp.bs.cms.modules.user.service.ITreasurerService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class TreasurerServiceImpl implements ITreasurerService {

    @Resource
    private TreasurerRemotePlus treasurerRemotePlus;

    @Override
    public ResponseEntity<Void> add(String erpId, Integer accountStatus) {
        String msg = treasurerRemotePlus.add(erpId, accountStatus);
        if (StrUtil.isEmpty(msg)) {
            return ResponseEntity.ok();
        } else {
            return ResponseEntity.error(msg);
        }
    }
}
