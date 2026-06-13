package com.naiterui.ehp.bs.emr.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.constants.DataCompleteTypeConstant;
import com.drstrong.health.assistant.model.dto.DataCompleteDTO;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.DateUtil;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.PatientFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import com.drstrong.health.user.vo.patient.PatientVO;
import com.naiterui.ehp.bs.emr.entity.mysql.LifeStyleRecord;
import com.naiterui.ehp.bs.emr.manage.DataCompleteManage;
import com.naiterui.ehp.bs.emr.mapper.LifeStyleRecordMapper;
import com.naiterui.ehp.bs.emr.service.ILifeStyleRecordService;
import com.naiterui.ehp.bs.emr.vo.LifeStyleRecordVO;
import com.naiterui.ehp.bs.emr.vo.LifeStyleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 生活方式记录表 服务实现类
 * </p>
 *
 * @author zkp
 * @since 2021-10-26
 */
@Service
@Slf4j
public class LifeStyleRecordServiceImpl extends ServiceImpl<LifeStyleRecordMapper, LifeStyleRecord> implements ILifeStyleRecordService {


    @Autowired
    private LifeStyleRecordMapper lifeStyleRecordMapper;
    @Autowired
    private UcUserFacade ucUserFacade;
    @Resource
    private DataCompleteManage dataCompleteManage;

    @Override
    public LifeStyleRecordVO getLifeStyle(Long userId){
        QueryWrapper<LifeStyleRecord> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(LifeStyleRecord::getUserId, userId).orderByDesc(LifeStyleRecord::getId);
        wrapper.last("LIMIT 1");
        LifeStyleRecord lifeStyleRecord = lifeStyleRecordMapper.selectOne(wrapper);
        LifeStyleRecordVO vo = LifeStyleRecordVO.builder().build();
        if (Objects.nonNull(lifeStyleRecord)){
            BeanUtils.copyProperties(lifeStyleRecord, vo);
        }
        return vo;
    }

    @Override
    public List<LifeStyleRecord> getAllLifeStyleByUserId(Long userId) {
        QueryWrapper<LifeStyleRecord> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(LifeStyleRecord::getUserId, userId).eq(LifeStyleRecord::getDelFlag,Boolean.FALSE);
        return this.list(wrapper);
    }

    @Override
    public void saveOrUpdateLifeStyle(LifeStyleRecordVO lifeStyleRecordVO) {
        Long userId = UserUtil.getUserId();
        LifeStyleRecord lifeStyleRecord = LifeStyleRecord.builder().build();
        BeanUtils.copyProperties(lifeStyleRecordVO, lifeStyleRecord);
        LifeStyleRecord selectOne = getTodayLifeStyleRecord(lifeStyleRecord.getUserId());
        if (Objects.nonNull(selectOne)){
            lifeStyleRecord.setId(selectOne.getId());
            lifeStyleRecord.setChangedBy(userId);
            try {
                // 数据完善度统计
                dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE,lifeStyleRecord.getUserId(),userId, Collections.singletonList(lifeStyleRecord),null);
            }catch (Exception e){
                log.error("数据完善度统计失败(生活方式上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}",lifeStyleRecord.getUserId(),userId,lifeStyleRecord);
            }
            updateById(lifeStyleRecord);
        }else {
            lifeStyleRecord.setRecordDate(DateUtil.parseDateToString(new Date(), DateUtil.DATE_FORMAT));
            lifeStyleRecord.setCreatedBy(userId);
            lifeStyleRecord.setChangedBy(userId);
            try {
                // 数据完善度统计
                dataCompleteManage.syncDataComplete(DataCompleteTypeConstant.LIFE_STYLE_RECORD_COMPLETE,lifeStyleRecord.getUserId(),userId, Collections.singletonList(lifeStyleRecord),null);
            }catch (Exception e){
                log.error("数据完善度统计失败(生活方式上传) ucPatientId:{} ucDoctorAssistantId:{} beforeData:{}",lifeStyleRecord.getUserId(),userId,lifeStyleRecord);
            }
            save(lifeStyleRecord);
        }
    }

    @Override
    public CommonResponse<PageResult<LifeStyleVO>> getListLifeStyle(Long patientId, Integer current, Integer size) {
        Page<LifeStyleRecord> page = new Page<>(current, size);
        LambdaQueryWrapper<LifeStyleRecord> queryWrapper = Wrappers.<LifeStyleRecord>lambdaQuery().eq(LifeStyleRecord::getUserId, patientId)
                .orderByDesc(LifeStyleRecord::getId);

        IPage<LifeStyleRecord> recordIPage = this.page(page, queryWrapper);
        List<LifeStyleRecord> records = recordIPage.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return CommonResponse.success(new PageResult<>(new ArrayList<>(), (int) recordIPage.getTotal(), current, size));
        }

        //查询上传人姓名
        Set<Long> changedByIds = records.stream()
                .filter(lifeStyleRecord -> lifeStyleRecord.getChangedBy() != 0)
                .map(LifeStyleRecord::getChangedBy)
                .collect(Collectors.toSet());
        Result<List<SimpleUcUserVO>> userInfoResult = ucUserFacade.getUcUserInfoByIds(new ArrayList<>(changedByIds));
        List<SimpleUcUserVO> userInfoResultList = Optional.ofNullable(userInfoResult).map(Result::getData).orElse(new ArrayList<>());
        Map<Long, SimpleUcUserVO> userMap = userInfoResultList.stream().collect(Collectors.toMap(SimpleUcUserVO::getId, Function.identity()));

        List<LifeStyleVO> resultList = records.stream().map(lifeStyleRecord -> {
            LifeStyleVO lifeStyleVO = new LifeStyleVO();
            BeanUtils.copyProperties(lifeStyleRecord, lifeStyleVO);
            lifeStyleVO.setChangedName(Optional.ofNullable(userMap.get(lifeStyleVO.getChangedBy())).map(SimpleUcUserVO::getRealName).orElse(""));
            return lifeStyleVO;
        }).collect(Collectors.toList());

        return CommonResponse.success(new PageResult<>(resultList, (int) recordIPage.getTotal(), size, current));

    }


    private LifeStyleRecord getTodayLifeStyleRecord(Long userId){
        QueryWrapper<LifeStyleRecord> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(LifeStyleRecord::getUserId, userId)
                .eq(LifeStyleRecord::getRecordDate, DateUtil.parseDateToString(new Date(), DateUtil.DATE_FORMAT));
        return lifeStyleRecordMapper.selectOne(wrapper);
    }
}
