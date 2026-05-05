package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.*;
import com.itheima.service.DeptService;
import com.itheima.service.EmpExprService;
import com.itheima.service.EmpService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmpServiceImpl extends ServiceImpl<EmpMapper, Emp> implements EmpService {
    @Autowired
    private DeptService deptService;
    @Autowired
    private EmpExprService exprService;

    /**
     * 修改员工信息
     *
     * @param emp 员工对象
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateEmp(Emp emp) {
        // 根据id更新员工的基本信息
        emp.setUpdateTime(LocalDateTime.now());
        updateById(emp);

        // 根据id批量删除员工的工作经历信息
        exprService.remove(new LambdaQueryWrapper<EmpExpr>().eq(EmpExpr::getEmpId, emp.getId()));

        // 批量保存员工的工作经历信息
        List<EmpExpr> exprList = emp.getExprList();
        if (exprList != null && !exprList.isEmpty()) {
            exprList.forEach(expr -> expr.setEmpId(emp.getId()));
            exprService.saveBatch(exprList);
        }

    }

    /**
     * 分页查询员工信息
     *
     * @param param 查询参数
     * @return 分页查询结果
     */
    @Override
    public PageResult<Emp> getPageResult(EmpQueryParam param) {
        Page<Emp> page=new Page<>(param.getPage(),param.getPageSize());
        page.addOrder(OrderItem.desc("update_time"));
//        LambdaQueryWrapper<Emp> queryWrapper = new LambdaQueryWrapper<>();
//        queryWrapper.like(param.getName()!=null&&!param.getName().isEmpty(), Emp::getName, param.getName())
//                .eq(param.getGender()!=null, Emp::getGender, param.getGender())
//                .between(param.getBegin() != null && param.getEnd() != null, Emp::getEntryDate, param.getBegin(), param.getEnd());
//
//        page=page(page,queryWrapper);

        // 使用lambdaQuery方法构建查询条件
        page = lambdaQuery().like(param.getName() != null && !param.getName().isEmpty(), Emp::getName, param.getName())
                .eq(param.getGender() != null, Emp::getGender, param.getGender())
                .between(param.getBegin() != null && param.getEnd() != null, Emp::getEntryDate, param.getBegin(), param.getEnd())
                .page(page);


        List<Emp> emps = page.getRecords();
        // 获取所有员工的部门id
        List<Integer> deptIds = emps.stream().map(emp -> emp.getDeptId()).collect(Collectors.toList());

        if (!deptIds.isEmpty()) {
            // 批量查询这些部门的信息
            List<Dept> depts = deptService.listByIds(deptIds);

            // 将部门名称封装到员工对象中
            emps.forEach(emp -> {
                depts.forEach(dept -> {
                    if (emp.getDeptId() != null && emp.getDeptId().equals(dept.getId())) {
                        emp.setDeptName(dept.getName());
                    }
                });
            });

//            Map<Integer, String> deptMap = depts.stream()
//
//                    .collect(Collectors.toMap(Dept::getId, Dept::getName));
//
//            emps.forEach(emp -> {
//
//                if (emp.getDeptId() != null) {
//
//                    emp.setDeptName(deptMap.get(emp.getDeptId()));
//
//                }
//
//            });
        }

        // 封装结果并返回
        return new PageResult<>(page.getTotal(), emps);
    }

    /**
     * 保存员工信息
     *
     * @param emp 员工信息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveEmp(Emp emp) {
        // 补全基础属性
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());

        // 保存员工基本信息
        save(emp);

        // 获取员工工作经历信息
        List<EmpExpr> exprList = emp.getExprList();

        if (exprList != null && !exprList.isEmpty()) {
            exprList.forEach(expr -> {
                expr.setEmpId(emp.getId());
            });
            // 批量保存工作经历信息
            exprService.saveBatch(exprList);
        }
    }

    /**
     * 查询员工信息
     *
     * @param id 员工ID
     * @return 员工信息
     */
    @Override
    public Emp getEmpById(Integer id) {
        Emp emp = getById(id);

        // 工作经历列表
        emp.setExprList(exprService.list(new LambdaQueryWrapper<EmpExpr>().eq(EmpExpr::getEmpId, id)));
        return emp;
    }

    /**
     * 批量删除员工信息
     *
     * @param ids 员工ID列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeEmpsByIds(List<Integer> ids) {
        // 调用service层方法批量删除员工信息
        removeBatchByIds(ids);

        // 删除员工工作经历信息
        exprService.remove(Wrappers.<EmpExpr>lambdaQuery().in(EmpExpr::getEmpId, ids));
    }
}
