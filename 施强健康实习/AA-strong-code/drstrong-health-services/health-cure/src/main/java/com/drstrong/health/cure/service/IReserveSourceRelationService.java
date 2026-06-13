package com.drstrong.health.cure.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.response.cure.ReserveSourceRelationResponse;
import com.drstrong.health.cure.entity.ReserveSourceRelation;
import com.drstrong.health.cure.vo.reserve.ReserveSourceRelationVO;

import java.util.List;

public interface IReserveSourceRelationService extends IService<ReserveSourceRelation> {

    List<ReserveSourceRelation> getByBusinessSource(List<String> businessSourceIds, Integer businessSourceType);

    ReserveSourceRelation getByBusinessSourceId(String businessSourceId, Integer businessSourceType);

    List<ReserveSourceRelation>  getByReserveId(Long reserveId);

    List<ReserveSourceRelationVO> getVOByReserveId(Long reserveId);

    List<ReserveSourceRelationVO> getVOByReserveIds(List<Long> reserveIds);

    ReserveSourceRelation getByReserveIdAndSourceId(Long reserveId, String businessSourceId, Integer businessSourceType);

    void logicRemove(List<ReserveSourceRelation> reserveSourceRelations);

    List<ReserveSourceRelationResponse> listReserveSourceRelation(List<String> businessIds);
}
