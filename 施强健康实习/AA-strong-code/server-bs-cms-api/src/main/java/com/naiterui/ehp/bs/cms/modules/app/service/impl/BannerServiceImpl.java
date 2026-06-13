package com.naiterui.ehp.bs.cms.modules.app.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.BannerInfoResponse;
import com.drstrong.health.message.mq.enums.NoticeTypeEnum;
import com.naiterui.ehp.bp.domain.BannerInfo;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.feign.HealthLogFeignPlus;
import com.naiterui.ehp.bs.cms.common.utils.DateUtils;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.mapper.BannerMapper;
import com.naiterui.ehp.bs.cms.modules.app.service.BannerService;
import com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO;
import com.naiterui.ehp.bs.cms.modules.doctorNotice.service.IDoctorNoticeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

import static com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO.OFF_ON_SHELF;
import static com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO.TYPE_POP;

@Slf4j
@Service
public class BannerServiceImpl implements BannerService {

    @Autowired
    private BannerMapper bannerMapper;
    @Autowired
    private IDoctorNoticeService doctorNoticeService;
    private static final String FILE_PATH_SALE ="/ehp/doctor/images";

    @Resource
    private HealthLogFeignPlus healthLogFeignPlus;

    @Override
    public PageVO<BannerInfoVO> queryPage(PageParamsVO pageParamsVO, BannerInfoVO bannerInfoVO) {
        QueryWrapper<BannerInfoVO> entityWrapper = this.buildEntityWrapper(bannerInfoVO);
        Page<BannerInfoVO> page = new Page<>();
        if (bannerInfoVO.getBannerType() != null && TYPE_POP == bannerInfoVO.getBannerType()){
            pageParamsVO.setOrderBy(null);
            page = this.bannerMapper.getPageOrderCreatAt(pageParamsVO.getPage() , entityWrapper);
        }else {
            page = this.bannerMapper.getPage(pageParamsVO.getPage() , entityWrapper);
        }
        return PageVO.toPageVo(page);
    }

    @Override
    public BannerInfoVO detail(Long id) {
        BannerInfoVO infoVO = bannerMapper.findById(id);
        return infoVO;
    }

    @Override
    public Long saveOrUpdate(BannerInfoVO modifyBanner, String operator) throws BusinessException {
        //2-弹出式活动，校验时间是否 重合
        if (modifyBanner.getBannerType() != null && modifyBanner.getBannerType() == TYPE_POP){
            List<BannerInfoVO> bannerInfoList =  bannerMapper.getBannerByType(OFF_ON_SHELF,TYPE_POP);
            if (!CollectionUtils.isEmpty(bannerInfoList)){
                for (BannerInfoVO bannerInfo : bannerInfoList){
                   if (!bannerInfo.getId().equals(modifyBanner.getId()) && DateUtils.checkDateCoincide(modifyBanner.getStartTime(),modifyBanner.getEndTime(),bannerInfo.getStartTime(),bannerInfo.getEndTime())){
                    throw new BusinessException(String.format("时间存在重合%s",bannerInfo.getTitle() != null ? bannerInfo.getTitle():""));
                   }
                }
            }
        }
        //判断状态：1.开始时间大于当前：未上架
        //        2.当前日期大于开始时间，小于结束时间，已上架
        //        3.当前日期大于结束时间，已下架
        if (modifyBanner.getStartTime().after(new Date())) {
            modifyBanner.setStatus(BannerInfoVO.NOT_ON_SALE);
        } else if (modifyBanner.getStartTime().before(new Date()) && modifyBanner.getEndTime().after(new Date())) {
            modifyBanner.setStatus(BannerInfoVO.ON_SALE);
        } else if (modifyBanner.getEndTime().before(new Date())) {
            modifyBanner.setStatus(OFF_ON_SHELF);
        }
        if (modifyBanner.getImgUrl() != null){
            modifyBanner.setImgUrl(modifyBanner.getImgUrl().replace(FILE_PATH_SALE, ""));
        }
        //排序：新增数据,将比序号大的全部往后加一
        //先查是否有大于1的数
        if (this.bannerMapper.getCount(modifyBanner.getDisplayOrder())>0){
            this.bannerMapper.updateFollowUp(modifyBanner.getDisplayOrder());
        }
        BannerInfo inf=new BannerInfo();
        BeanUtils.copyProperties(modifyBanner,inf);
        if (modifyBanner.getId() != null) {
            this.bannerMapper.updateBanner(inf,operator);
        } else {
            this.bannerMapper.insertBanner(inf,operator);
        }
        return inf.getId();
    }

    @Override
    public void pollingStatus() {
        List<BannerInfo> bannerInfos= this.bannerMapper.getList();
        for (BannerInfo bannerInfo:bannerInfos){
            Integer status=bannerInfo.getStatus();
            if (bannerInfo.getStartTime().after(new Date())) {
                bannerInfo.setStatus(BannerInfoVO.NOT_ON_SALE);
            } else if (bannerInfo.getStartTime().before(new Date()) && bannerInfo.getEndTime().after(new Date())) {
                bannerInfo.setStatus(BannerInfoVO.ON_SALE);
                // 轮播图或弹窗状态改为上线时触发
                this.doctorNoticeService.noticeDoctorOperateActivity(bannerInfo);
            } else if (bannerInfo.getEndTime().before(new Date())) {
                bannerInfo.setStatus(OFF_ON_SHELF);
                // 公告过期，将未读的公告改为已读
                if (!Objects.equals(status, bannerInfo.getStatus())) {
                    healthLogFeignPlus.isAllReadByBusinessId(NoticeTypeEnum.OPERATE_ACTIVITY.getSource(), String.valueOf(bannerInfo.getId()));
                }
            }
            if (status !=bannerInfo.getStatus()){
                this.bannerMapper.updateBanner(bannerInfo,"批处理");
            }
        }


    }

    @Override
    public List<BannerInfoResponse> listByIds(List<Long> ids) {
        if (CollUtil.isEmpty(ids)) {
            return new ArrayList<>();
        }
        List<BannerInfo> bannerInfos = bannerMapper.selectBatchIds(ids);
        if (CollectionUtils.isEmpty(bannerInfos)) {
            return new ArrayList<>();
        }
        List<BannerInfoResponse> bannerInfoResponses = new ArrayList<>();
        for (BannerInfo bannerInfo : bannerInfos) {
            BannerInfoResponse bannerInfoResponse = new BannerInfoResponse();
            BeanUtils.copyProperties(bannerInfo, bannerInfoResponse);
            bannerInfoResponses.add(bannerInfoResponse);
        }
        return bannerInfoResponses;
    }

    private QueryWrapper<BannerInfoVO> buildEntityWrapper(BannerInfoVO bannerInfoVO) {
        QueryWrapper<BannerInfoVO> entityWrapper = new QueryWrapper<>();
        Integer status = bannerInfoVO.getStatus();
        entityWrapper.in(status != null,  " status", status);
        String title = bannerInfoVO.getTitle();
        entityWrapper.like(StringUtils.isNotBlank(title), "title", title);
        entityWrapper.eq(bannerInfoVO.getBannerType()!=null,"banner_type",bannerInfoVO.getBannerType());
        return entityWrapper;
    }

}
