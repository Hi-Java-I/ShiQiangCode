package com.naiterui.ehp.bs.emr.service;

import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.emr.dto.request.ShareDiseaseCaseRequest;
import com.naiterui.ehp.bs.emr.entity.mysql.ShareDiseaseCase;
import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.emr.vo.ShareDiseaseCaseVO;

/**
 * <p>
 * 分享病例 服务类
 * </p>
 *
 * @author lx
 * @since 2023-03-23
 */
public interface IShareDiseaseCaseService extends IService<ShareDiseaseCase> {

    Result<Void> saveAndSend(ShareDiseaseCaseRequest request);

    Result<ShareDiseaseCaseVO> detail(Long shareDiseaseCaseId);

}
