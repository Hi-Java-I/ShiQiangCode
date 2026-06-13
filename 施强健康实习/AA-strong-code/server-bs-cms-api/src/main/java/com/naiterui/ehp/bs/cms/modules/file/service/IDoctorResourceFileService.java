package com.naiterui.ehp.bs.cms.modules.file.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.modules.file.dto.DoctorResourceFileSearchDTO;
import com.naiterui.ehp.bs.cms.modules.file.entity.DoctorResourceFile;
import com.naiterui.ehp.bs.cms.modules.file.vo.DoctorResourceFileVO;

/**
 * <p>
 * 医生端资源文件 服务类
 * </p>
 *
 * @author lx
 * @since 2023-01-03
 */
public interface IDoctorResourceFileService extends IService<DoctorResourceFile> {

    Result<PageResult<DoctorResourceFileVO>> pageDoctorResourceFile(DoctorResourceFileSearchDTO searchDTO);
}
