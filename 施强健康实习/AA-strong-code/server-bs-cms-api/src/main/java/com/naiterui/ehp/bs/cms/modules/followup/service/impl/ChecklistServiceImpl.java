package com.naiterui.ehp.bs.cms.modules.followup.service.impl;

import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.followup.remote.api.FollowupServiceApi;
import com.drstrong.health.followup.remote.domain.vo.FollowUpPlanDetailVO;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.activity.feign.IEmrFeignClient;
import com.naiterui.ehp.bs.cms.modules.file.enums.FileUploadEnum;
import com.naiterui.ehp.bs.cms.modules.file.service.FileService;
import com.naiterui.ehp.bs.cms.modules.followup.controller.dto.PictureChecklistSendDTO;
import com.naiterui.ehp.bs.cms.modules.followup.service.IChecklistService;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Objects;


@Service
@Slf4j
public class ChecklistServiceImpl implements IChecklistService {

    @Autowired
    private FollowupServiceApi followupServiceApi;

    @Autowired
    private FileService fileService;

    @Autowired
    private IEmrFeignClient emrFeignClient;

    @Override
    public void savePictureChecklist(PictureChecklistSendDTO pictureChecklistSendDTO) throws BusinessException {
        Long userId = UserUtils.getUser().getId();
        Ensure.that(Objects.nonNull(pictureChecklistSendDTO) && Objects.nonNull(pictureChecklistSendDTO.getAdPlanId())).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        //获取随访计划详情
        Long adPlanId = pictureChecklistSendDTO.getAdPlanId();
        CommonResponse<FollowUpPlanDetailVO> followUpPlanDetailResult = followupServiceApi.cmsFollowUpPlanDetail(adPlanId);
        if (Objects.isNull(followUpPlanDetailResult) || !followUpPlanDetailResult.isSuccess() || Objects.isNull(followUpPlanDetailResult.getData())) {
            log.error("获取随访详情失败");
            throw new BusinessException("获取随访详情失败");
        }
        // 保存或更新检查单图片
        emrFeignClient.savePictureChecklist(pictureChecklistSendDTO, userId);
    }
}
