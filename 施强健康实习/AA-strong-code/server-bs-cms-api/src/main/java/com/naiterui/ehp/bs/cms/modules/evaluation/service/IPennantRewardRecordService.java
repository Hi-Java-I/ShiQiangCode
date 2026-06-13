package com.naiterui.ehp.bs.cms.modules.evaluation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.evaluation.remote.domain.dto.PennantRewardRecordSearchDTO;
import com.naiterui.ehp.bs.cms.modules.evaluation.entity.PennantRewardRecord;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * <p>
 * 赠送锦旗记录表 服务类
 * </p>
 *
 * @author xushaohua
 * @since 2022-08-08
 */
public interface IPennantRewardRecordService extends IService<PennantRewardRecord> {


    void exportPennantRewardRecordList(PennantRewardRecordSearchDTO dto, HttpServletRequest request, HttpServletResponse response);
}
