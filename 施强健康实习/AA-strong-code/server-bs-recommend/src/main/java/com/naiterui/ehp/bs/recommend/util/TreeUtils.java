package com.naiterui.ehp.bs.recommend.util;

import cn.strong.erp.query.model.DepartmentVo;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class TreeUtils {
    public static List<DepartmentVo> convertDptTreeToList(DepartmentVo tree) {
        List<DepartmentVo> ids = new ArrayList<>();

        Queue<DepartmentVo> q = new LinkedList<>();
        q.add(tree);
        while (!q.isEmpty()) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                DepartmentVo node = q.poll();
                ids.add(convert(node));
                if (node.getChild() != null && node.getChild().size() > 0) {
                    q.addAll(node.getChild());
                }
            }
        }
        return ids;
    }

    public static DepartmentVo convert(DepartmentVo vo) {
        DepartmentVo d = new DepartmentVo();
        BeanUtils.copyProperties(vo, d, "child");
        return d;
    }
}
