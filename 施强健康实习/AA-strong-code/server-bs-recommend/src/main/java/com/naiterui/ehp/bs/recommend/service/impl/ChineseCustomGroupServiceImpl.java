package com.naiterui.ehp.bs.recommend.service.impl;

import com.naiterui.common.redis.annotation.CacheLock;
import com.naiterui.common.redis.annotation.LockedComplexObject;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomGroup;
import com.naiterui.ehp.bs.recommend.constant.LockConstant;
import com.naiterui.ehp.bs.recommend.dao.IChineseCustomGroupDao;
import com.naiterui.ehp.bs.recommend.exception.BusinessExceptionEnum;
import com.naiterui.ehp.bs.recommend.service.IChineseCustomGroupService;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.ChineseCustomGroupAddVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseCustomGroupVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ChineseCustomGroupServiceImpl implements IChineseCustomGroupService {

    @Autowired
    private IChineseCustomGroupDao chineseCustomGroupDao;

    @Override
    @CacheLock(lockedPrefix = LockConstant.ADD_CHINESE_CUSTOM_GROUP)
    public ResponseVO<Boolean> add(@LockedComplexObject(field = "doctorId") ChineseCustomGroupAddVO addVO) {
        Long doctorId = addVO.getDoctorId();
        String groupName = addVO.getGroupName();
        ChineseCustomGroup customGroup = chineseCustomGroupDao.findByDoctorIdAndGroupName(doctorId, groupName);
        if (customGroup != null) {
            return PublicService.returnResponseVO(BusinessExceptionEnum.GROUP_NAME_ALREADY_EXISTS.getCode(), BusinessExceptionEnum.GROUP_NAME_ALREADY_EXISTS.getValue(), false);
        }
        ChineseCustomGroup chineseCustomGroup = new ChineseCustomGroup();
        chineseCustomGroup.setDoctorId(doctorId);
//        chineseCustomGroup.setUcDoctorId(addVO.getUcDoctorId());
        chineseCustomGroup.setGroupName(groupName);
        Date nowDate = new Date();
        chineseCustomGroup.setCreatedAt(nowDate);
        chineseCustomGroup.setChangedAt(nowDate);
        chineseCustomGroup.setVersion(0);
        chineseCustomGroup.setInvalid(0);
        chineseCustomGroupDao.save(chineseCustomGroup);
        return PublicService.returnResponseVO(true);
    }

    @Override
    public ResponseVO<List<ChineseCustomGroupVO>> list(Long doctorId) {
        List<ChineseCustomGroupVO> voList = new ArrayList<>();
        List<ChineseCustomGroup> list = chineseCustomGroupDao.list(doctorId);
        for (ChineseCustomGroup group : list) {
            ChineseCustomGroupVO vo = new ChineseCustomGroupVO();
            vo.setGroupId(group.getId());
            vo.setGroupName(group.getGroupName());
            voList.add(vo);
        }
        return PublicService.returnResponseVO(voList);
    }
}
