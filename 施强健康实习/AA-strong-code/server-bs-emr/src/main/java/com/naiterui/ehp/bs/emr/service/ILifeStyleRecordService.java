package com.naiterui.ehp.bs.emr.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.emr.entity.mysql.LifeStyleRecord;
import com.naiterui.ehp.bs.emr.vo.LifeStyleRecordVO;
import com.naiterui.ehp.bs.emr.vo.LifeStyleVO;

import java.util.List;

/**
 * <p>
 * 生活方式记录表 服务类
 * </p>
 *
 * @author zkp
 * @since 2021-10-26
 */
public interface ILifeStyleRecordService extends IService<LifeStyleRecord> {



    LifeStyleRecordVO getLifeStyle(Long userId);


    List<LifeStyleRecord> getAllLifeStyleByUserId(Long userId);

    void saveOrUpdateLifeStyle(LifeStyleRecordVO lifeStyleRecordVO);

    CommonResponse<PageResult<LifeStyleVO>> getListLifeStyle(Long patientId, Integer current, Integer size);
}
