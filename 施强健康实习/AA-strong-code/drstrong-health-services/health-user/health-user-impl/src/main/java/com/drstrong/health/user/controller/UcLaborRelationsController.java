package com.drstrong.health.user.controller;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcLaborRelationsFacade;
import com.drstrong.health.user.dto.LaborRelationsDTO;
import com.drstrong.health.user.entity.UcLaborRelationsEntity;
import com.drstrong.health.user.enums.LaborRelationEnum;
import com.drstrong.health.user.service.ucenter.IUcLaborRelationsService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 劳务关系
 */
@RestController
@RequestMapping("/user/labor-relations")
public class UcLaborRelationsController implements UcLaborRelationsFacade {
    @Resource
    private IUcLaborRelationsService ucLaborRelationsService;


    @Override
    public Result<Void> saveLaborRelations(LaborRelationsDTO laborRelationsDTO) {
        Ensure.that(laborRelationsDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        UcLaborRelationsEntity laborRelationsEntity = UcLaborRelationsEntity.builder().build();
        BeanUtil.copyProperties(laborRelationsDTO, laborRelationsEntity);
        this.ucLaborRelationsService.save(laborRelationsEntity);
        return Result.success();
    }

    @Override
    public Result<Void> saveOrUpdateLaborRelations(LaborRelationsDTO laborRelationsDTO) {
        Ensure.that(laborRelationsDTO).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(laborRelationsDTO.getUcUserId()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Ensure.that(laborRelationsDTO.getLaborStatus()).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        UcLaborRelationsEntity laborRelationsEntity = ucLaborRelationsService.getByUcUserId(laborRelationsDTO.getUcUserId());
        if (Objects.nonNull(laborRelationsEntity)){
            laborRelationsEntity.setLaborStatus(laborRelationsDTO.getLaborStatus());
        }else {
            laborRelationsEntity = UcLaborRelationsEntity.builder()
                    .ucUserId(laborRelationsDTO.getUcUserId())
                    .laborStatus(laborRelationsDTO.getLaborStatus())
                    .build();
        }
        this.ucLaborRelationsService.saveOrUpdate(laborRelationsEntity);
        return Result.success();
    }

    @Override
    public Result<Void> batchLaborRelations(List<LaborRelationsDTO> laborRelationsDTOList) {
        List<UcLaborRelationsEntity> laborRelationsEntityList = BeanUtil.copyToList(laborRelationsDTOList, UcLaborRelationsEntity.class);
        this.ucLaborRelationsService.saveBatch(laborRelationsEntityList);
        return Result.success();
    }

    @Override
    public Result<Integer> getLaborRelations(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        UcLaborRelationsEntity laborRelationsEntity = ucLaborRelationsService.getByUcUserId(ucUserId);
        if (Objects.nonNull(laborRelationsEntity)){
            return Result.success(laborRelationsEntity.getLaborStatus());
        }
        return Result.success(LaborRelationEnum.FLEXIBLE_EMPLOYMENT.getValue());
    }
}
