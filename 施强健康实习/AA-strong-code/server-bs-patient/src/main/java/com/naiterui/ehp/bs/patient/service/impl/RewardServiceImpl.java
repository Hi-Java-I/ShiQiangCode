package com.naiterui.ehp.bs.patient.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bp.domain.Reward;
import com.naiterui.ehp.bp.domain.RewardProp;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import org.slf4j.LoggerFactory;
import com.naiterui.common.repository.page.CustomizedPageConvertor;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bs.patient.dao.IDoctorDao;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.patient.dao.IRewardDao;
import com.naiterui.ehp.bs.patient.dao.IRewardPropDao;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IRewardService;
import com.naiterui.ehp.bs.patient.utils.ImgUtil;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.doctor.RewardPropVO;
import com.naiterui.ehp.bs.patient.vo.doctor.RewardVO;

@Service
public class RewardServiceImpl implements IRewardService {

    private Logger logger = LoggerFactory.getLogger(RewardServiceImpl.class);

    @Autowired
    private IRewardDao rewardDao;

    @Autowired
    private IRewardPropDao rewardPropDao;

    @Autowired
    private IDoctorDao doctorDao;

    @Autowired
    private IPatientDao patientDao;

    @Override
    public PageVO<RewardVO> getRewardListByDoctorId(Long doctorId, Integer page, Integer num) throws BusinessException {
        Doctor doctor = this.doctorDao.get(doctorId);
        if (doctor == null || doctor.getAccountStatus() != 0) {
            this.logger.error("---------- getRewardListByDoctor Error ; doctor account status wrong : doctorId {}", doctorId);
            throw new PatientBusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
        }
        // 获取所有的打赏物品
        List<RewardProp> rewardPropList = this.rewardPropDao.getAllRewardProp();
        // 用type为key保存打赏物品对象
        Map<String, RewardProp> rewardPropMap = new HashMap<>();
        for (RewardProp rewardProp : rewardPropList) {
            rewardPropMap.put(rewardProp.getId() + "", rewardProp);
        }

        // 获取医生的打赏信息
        Map<String, Object> rewardMap = this.rewardDao.getRewardListByDoctorId(doctorId, page, num);
        // 返回的打赏列表信息
        List<RewardVO> rewardVoList = new ArrayList<>();
        if (null != rewardMap.get("list")) {
            // 医生打赏信息
            List<Reward> rewardList = (List<Reward>) rewardMap.get("list");
            for (Reward reward : rewardList) {
                RewardVO rewardVo = new RewardVO();
                rewardVo.setDoctorId(doctorId);
                Patient patient = this.patientDao.getPatient(reward.getPatientId());
                String patientName = "";
                // 患者不存在，显示存在的患者打赏
                if (patient == null) {
                    continue;
                } else {
                    // 患者姓名匿名显示
                    patientName = patient.getName() != null ? patient.getName().trim() : patient.getNickName().trim();
                    if (!"".equals(patientName)) {
                        patientName = patientName.substring(0, 1) + "**";
                    }
                }
                rewardVo.setPatientName(patientName);
                rewardVo.setRewardTime(reward.getCreateAt());
                rewardVo.setStatus(reward.getStatus());
                String rewardType = reward.getRewardInfo();
                if (null != rewardType && !"".equals(rewardType)) {
                    String[] rewardArr = rewardType.split(",");
                    // 补全打赏物品信息
                    List<RewardPropVO> rewardPropVoList = new ArrayList<>();
                    for (String aRewardArr : rewardArr) {
                        RewardPropVO rewardPropVo = new RewardPropVO();
                        RewardProp rewardProp = rewardPropMap.get(aRewardArr);
                        BeanUtils.copyProperties(rewardProp, rewardPropVo);
                        rewardPropVo.setImgUrl(rewardProp.getImgUrl() != null ? ImgUtil.getRewardImgDomain(rewardProp.getImgUrl()) : "");
                        rewardPropVo.setRewardId(rewardProp.getId());
                        rewardPropVoList.add(rewardPropVo);
                    }
                    rewardVo.setRewardPropList(rewardPropVoList);
                }
                rewardVoList.add(rewardVo);
            }
        }
        PageVO<RewardVO> pageVo = new PageVO<>();
        pageVo = CustomizedPageConvertor.buildPageVOWithCustom(page, num, rewardVoList,((Long)rewardMap.get("totalCount")).intValue());
        return pageVo;
    }

    @Override
    public RewardVO getRewardByCommentAndConsultSession(Long commentId, Long consultSessionId) throws BusinessException {
        Reward reward = this.rewardDao.getRewardByCommentAndConsultSession(commentId, consultSessionId);
        if (reward != null) {
            RewardVO rewardVo = new RewardVO();
            BeanUtils.copyProperties(reward, rewardVo);
            return rewardVo;
        }
        return null;
    }

}
