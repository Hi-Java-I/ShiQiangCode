package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.response.cure.ReserveStatisticsResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.cure.dto.DrReserveStatisticsDTO;
import com.drstrong.health.cure.entity.DrReserveStatistics;
import com.drstrong.health.cure.mapper.DrReserveStatisticsMapper;
import com.drstrong.health.cure.service.reserve.IDrReserveStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
public class DrReserveStatisticsImpl extends ServiceImpl<DrReserveStatisticsMapper, DrReserveStatistics> implements IDrReserveStatisticsService {


    @Override
    public CommonResponse<ReserveStatisticsResponse> getLastDrReserveStatistics(Long ucDoctorId) {
        DrReserveStatistics reserveStatistics = this.getOne(Wrappers.<DrReserveStatistics>lambdaQuery()
                .eq(DrReserveStatistics::getUcDoctorId, ucDoctorId)
                .orderByDesc(DrReserveStatistics::getId)
                .last(" limit 1"));
        if (reserveStatistics == null) {
            return CommonResponse.success();
        }
        // 统计未读数量
        int count = this.count(Wrappers.<DrReserveStatistics>lambdaQuery()
                .eq(DrReserveStatistics::getUcDoctorId, ucDoctorId)
                .eq(DrReserveStatistics::getReadFlag, DrReserveStatistics.UNREAD));
        ReserveStatisticsResponse response = getReserveStatisticsResponse(reserveStatistics);
        response.setUnReadCount(count);
        return CommonResponse.success(response);
    }

    private ReserveStatisticsResponse getReserveStatisticsResponse(DrReserveStatistics reserveStatistics) {
        ReserveStatisticsResponse response = BeanMapper.map(reserveStatistics, ReserveStatisticsResponse.class);
        response.setId(reserveStatistics.getId());
        return response;
    }

    @Override
    public PageResult<ReserveStatisticsResponse> getReserveStatisticsList(DrReserveStatisticsDTO dto) {
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "暂无权限");
        dto.setUcDoctorId(UserUtil.getUserId());
        IPage<DrReserveStatistics> drReserveStatisticsResponse = this.page(new Page<>(dto.getPageNo(), dto.getPageSize()),
                Wrappers.<DrReserveStatistics>lambdaQuery()
                .eq(DrReserveStatistics::getUcDoctorId, dto.getUcDoctorId())
                .orderByDesc(DrReserveStatistics::getId));
        if (CollectionUtil.isEmpty(drReserveStatisticsResponse.getRecords())) {
            return new PageResult<>(new ArrayList<>(), 0, dto.getPageNo(), dto.getPageSize());
        }
        List<ReserveStatisticsResponse> vos = new ArrayList<>();
        for (DrReserveStatistics drReserveStatistics : drReserveStatisticsResponse.getRecords()) {
            vos.add(getReserveStatisticsResponse(drReserveStatistics));
        }
        return new PageResult<>(vos, (int) drReserveStatisticsResponse.getTotal(), dto.getPageNo(), dto.getPageSize());
    }

    @Override
    public Boolean readReserveStatistics(DrReserveStatisticsDTO drReserveStatisticsDTO) {
        AssertUtils.notNull(drReserveStatisticsDTO.getDrReserveStatisticsId(), "ID不能为空");
        drReserveStatisticsDTO.setUcDoctorId(UserUtil.getUserId());
        DrReserveStatistics statistics = this.getById(drReserveStatisticsDTO.getDrReserveStatisticsId());
        if (statistics == null) {
            return false;
        }
        AssertUtils.notTrue(!statistics.getUcDoctorId().equals(drReserveStatisticsDTO.getUcDoctorId()), "无权限");
        statistics.setChangedAt(new Date()).setChangedBy(UserUtil.getUserId().toString()).setReadFlag(DrReserveStatistics.READ);
        this.updateById(statistics);
        return true;
    }

    @Override
    public Boolean readAllReserveStatistics(DrReserveStatisticsDTO drReserveStatisticsDTO) {
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(UserUtil.getRole()), "暂无权限");
        drReserveStatisticsDTO.setUcDoctorId(UserUtil.getUserId());
        this.update(Wrappers.<DrReserveStatistics>lambdaUpdate()
                .eq(DrReserveStatistics::getUcDoctorId, drReserveStatisticsDTO.getUcDoctorId())
                .set(DrReserveStatistics::getReadFlag, DrReserveStatistics.READ)
                .set(DrReserveStatistics::getChangedBy, drReserveStatisticsDTO.getUcDoctorId().toString())
        );
        return true;
    }

    @Override
    public Map<Long, Boolean> batchCheckStatisticsExistForReserveDate(List<Long> ucDoctorIds, Date reserveDate) {
        List<DrReserveStatistics> existingStats = this.list(
                Wrappers.<DrReserveStatistics>lambdaQuery()
                        .in(DrReserveStatistics::getUcDoctorId, ucDoctorIds)
                        .eq(DrReserveStatistics::getReserveDate, reserveDate));

        Map<Long, Boolean> existsMap = new HashMap<>();
        for (DrReserveStatistics stat : existingStats) {
            existsMap.put(stat.getUcDoctorId(), true);
        }

        // 对于未查询到的ucDoctorId，其值默认为false
        ucDoctorIds.forEach(id -> existsMap.putIfAbsent(id, false));

        return existsMap;
    }

}
