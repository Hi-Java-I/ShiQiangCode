package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.dto.cure.HospitalBranchInfoDTO;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.cure.entity.HospitalBranchInfoEntity;

import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/12/21 15:01
 */
public interface HospitalBranchInfoService extends IService<HospitalBranchInfoEntity> {

    /**
     * 查询医院分店信息
     *
     * @param dto
     * @return
     */
    List<HospitalBranchInfoResponse> list(HospitalBranchInfoDTO dto);
}
