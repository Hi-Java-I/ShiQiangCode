package com.naiterui.ehp.bs.cms.modules.doctorNotice.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.doctorNotice.vo.NoticeDetailVO;

import java.util.List;

@DS(DsName.EHP)
public interface NoticeDetailMapper {

    Long insertNoticeDetail(NoticeDetailVO noticeDetailVO);

    List<Long> queryHaveCreateNoticeUcUserId(List<Long> ucUserIdList);

}
