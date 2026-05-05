package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.pojo.Emp;
import com.itheima.pojo.EmpQueryParam;
import com.itheima.pojo.PageResult;

import java.util.List;

public interface EmpService extends IService<Emp> {
    /**
     * 修改员工信息
     * @param emp 员工对象
     */
    void updateEmp(Emp emp);

    /**
     * 分页查询员工信息
     * @param param 查询参数
     * @return 分页查询结果
     */
    PageResult<Emp> getPageResult(EmpQueryParam param);
    /**
     * 保存员工信息
     * @param emp 员工信息
     */
    void saveEmp(Emp emp);
    /**
     * 查询员工信息
     * @param id 员工ID
     * @return 员工信息
     */
    Emp getEmpById(Integer id);
/**
     * 批量删除员工信息
     * @param ids 员工ID列表
     */
    void removeEmpsByIds(List<Integer> ids);
}
