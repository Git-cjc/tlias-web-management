package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mapper.ClazzMapper;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.ClazzQueryParam;
import com.itheima.pojo.Emp;
import com.itheima.pojo.PageResult;
import com.itheima.service.ClazzService;
import com.itheima.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class ClazzServiceImpl extends ServiceImpl<ClazzMapper, Clazz> implements ClazzService {
    @Autowired
    private EmpService empService;

    /**
     * 分页查询班级信息
     *
     * @param param 查询参数
     * @return 分页查询结果
     */
    @Override
    public PageResult<Clazz> getPageResult(ClazzQueryParam param) {
        Page<Clazz> page = new Page<>(param.getPage(), param.getPageSize());
        page.addOrder(OrderItem.desc("update_time"));

        page = lambdaQuery()
                .like(param.getName() != null && !param.getName().isEmpty(), Clazz::getName, param.getName())
                .between(param.getBegin() != null && param.getEnd() != null, Clazz::getEndDate, param.getBegin(), param.getEnd())
                .page(page);

        fillMasterNameAndStatus(page.getRecords());
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    /**
     * 新增班级
     *
     * @param clazz 班级信息
     */
    @Override
    public void saveClazz(Clazz clazz) {
        clazz.setCreateTime(LocalDateTime.now());
        clazz.setUpdateTime(LocalDateTime.now());
        save(clazz);
    }

    /**
     * 修改班级
     *
     * @param clazz 班级信息
     */
    @Override
    public void updateClazz(Clazz clazz) {
        clazz.setUpdateTime(LocalDateTime.now());
        updateById(clazz);
    }

    private void fillMasterNameAndStatus(List<Clazz> clazzList) {
        if (clazzList == null || clazzList.isEmpty()) {
            return;
        }

        List<Integer> masterIds = clazzList.stream()
                .map(Clazz::getMasterId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        if (!masterIds.isEmpty()) {
            Map<Integer, String> masterNameMap = empService.listByIds(masterIds).stream()
                    .collect(Collectors.toMap(Emp::getId, Emp::getName));

            clazzList.forEach(clazz -> clazz.setMasterName(masterNameMap.get(clazz.getMasterId())));
        }

        LocalDate now = LocalDate.now();
        clazzList.forEach(clazz -> clazz.setStatus(getStatus(clazz, now)));
    }

    private String getStatus(Clazz clazz, LocalDate now) {
        if (clazz.getBeginDate() != null && now.isBefore(clazz.getBeginDate())) {
            return "未开班";
        }
        if (clazz.getEndDate() != null && now.isAfter(clazz.getEndDate())) {
            return "已结课";
        }
        return "已开班";
    }
}
