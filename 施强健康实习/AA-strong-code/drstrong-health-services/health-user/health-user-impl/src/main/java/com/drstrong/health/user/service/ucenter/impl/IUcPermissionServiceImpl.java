package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.UcPermissionDao;
import com.drstrong.health.user.entity.UcPermissionEntity;
import com.drstrong.health.user.service.ucenter.IUcPermissionService;
import com.drstrong.health.user.vo.UcPermissionVO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2021/11/2
 */
@Service
public class IUcPermissionServiceImpl extends ServiceImpl<UcPermissionDao,UcPermissionEntity> implements IUcPermissionService {


    @Override
    public List<UcPermissionVO> getPermission() {
        List<UcPermissionVO> permission = baseMapper.getPermission().stream().map(x -> BeanUtil.toBean(x, UcPermissionVO.class)).collect(Collectors.toList());
        List<UcPermissionVO> parentList = permission.stream().filter(tree -> tree.getParentId() == 0L ).collect(Collectors.toList());
        Map<Long, List<UcPermissionVO>> childMap = permission.stream().filter(tree -> tree.getParentId() != 0L).collect(Collectors.groupingBy(UcPermissionVO::getParentId));
        findChildren(parentList,childMap);
        return parentList;
    }

    /**
     * 查找子集
     */
    private static void findChildren(List<UcPermissionVO> parentList,Map<Long, List<UcPermissionVO>> child){
        for (UcPermissionVO parent : parentList) {
            List<UcPermissionVO> childList = child.get(parent.getId());
            if (CollectionUtils.isNotEmpty(childList)) {
                parent.setChildren(childList);
                findChildren(childList,child);
            }
        }

    }

}
