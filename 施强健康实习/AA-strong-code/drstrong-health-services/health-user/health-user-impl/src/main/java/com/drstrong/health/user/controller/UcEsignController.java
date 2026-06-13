package com.drstrong.health.user.controller;


import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcEsignFacade;
import com.drstrong.health.user.dto.EsignDTO;
import com.drstrong.health.user.entity.UcEsignEntity;
import com.drstrong.health.user.service.ucenter.IUcEsignService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * 电子签章
 */
@RestController
@RequestMapping("/user/esign")
public class UcEsignController implements UcEsignFacade {
    @Resource
    private IUcEsignService ucEsignService;

    @Override
    public Result<Void> saveEsign(EsignDTO esignDTO) {
        Ensure.that(esignDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        UcEsignEntity esignEntity = UcEsignEntity.builder().build();
        BeanUtil.copyProperties(esignDTO, esignEntity);
        this.ucEsignService.save(esignEntity);
        return Result.success();
    }

    @Override
    public Result<Void> batchSaveEsign(List<EsignDTO> esignDTOList) {
        List<UcEsignEntity> ucEsignEntityList = BeanUtil.copyToList(esignDTOList, UcEsignEntity.class);
        this.ucEsignService.saveBatch(ucEsignEntityList);
        return Result.success();
    }
}
