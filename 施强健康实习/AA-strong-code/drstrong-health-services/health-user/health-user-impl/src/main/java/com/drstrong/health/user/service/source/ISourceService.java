package com.drstrong.health.user.service.source;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.dto.MedicalGroupDTO;
import com.drstrong.health.user.dto.request.source.SourceCommonRequest;
import com.drstrong.health.user.entity.SourceConfigEntity;

/**
 * @Author andy
 * @CDate 2025/3/14
 */
public interface ISourceService {
    Object dynamicScanInfo(SourceCommonRequest sourceCommonRequest);

    MedicalGroupDTO getGroupInfo(Long groupCode);
}