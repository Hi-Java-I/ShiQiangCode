package com.naiterui.ehp.bs.cms.modules.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bs.cms.modules.file.dto.DoctorResourceFileSearchDTO;
import com.naiterui.ehp.bs.cms.modules.file.entity.DoctorResourceFile;
import com.naiterui.ehp.bs.cms.modules.file.mapper.DoctorResourceFileMapper;
import com.naiterui.ehp.bs.cms.modules.file.service.IDoctorResourceFileService;
import com.naiterui.ehp.bs.cms.modules.file.vo.DoctorResourceFileVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 医生端资源文件 服务实现类
 * </p>
 *
 * @author lx
 * @since 2023-01-03
 */
@Slf4j
@Service
public class DoctorResourceFileServiceImpl extends ServiceImpl<DoctorResourceFileMapper, DoctorResourceFile> implements IDoctorResourceFileService {

    @Value("${strong.storage.config.domain}")
    private String fileDomain;

    @Override
    public Result<PageResult<DoctorResourceFileVO>> pageDoctorResourceFile(DoctorResourceFileSearchDTO searchDTO) {
        Integer pageNo = searchDTO.getPageNo();
        Integer pageSize = searchDTO.getPageSize();
        Page<DoctorResourceFile> page = new Page<>(pageNo, pageSize);

        LambdaQueryWrapper<DoctorResourceFile> queryWrapper = Wrappers.<DoctorResourceFile>lambdaQuery()
                .likeRight(StringUtils.isNotEmpty(searchDTO.getCreatedByName()), DoctorResourceFile::getCreatedByName, searchDTO.getCreatedByName())
                .orderByDesc(DoctorResourceFile::getId);
        IPage<DoctorResourceFile> pageResult = this.page(page, queryWrapper);
        List<DoctorResourceFile> records = pageResult.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return Result.success(new PageResult<>(new ArrayList<>(), (int) pageResult.getTotal(), pageNo, pageSize));
        }
        List<DoctorResourceFileVO> collect = records.stream().map(this::buildDoctorResourceFileVO).collect(Collectors.toList());
        return Result.success(new PageResult<>(collect, (int) pageResult.getTotal(), pageNo, pageSize));
    }

    private DoctorResourceFileVO buildDoctorResourceFileVO(DoctorResourceFile doctorResourceFile){
        DoctorResourceFileVO doctorResourceFileVO = new DoctorResourceFileVO();
        BeanUtils.copyProperties(doctorResourceFile, doctorResourceFileVO);
        doctorResourceFileVO.setFilePath(String.format("%s%s", fileDomain, doctorResourceFile.getFilePath()));
        return doctorResourceFileVO;
    }
}
