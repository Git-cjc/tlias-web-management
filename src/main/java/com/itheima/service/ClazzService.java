package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.ClazzQueryParam;
import com.itheima.pojo.PageResult;

public interface ClazzService extends IService<Clazz> {
    /**
     * 分页查询班级信息
     *
     * @param param 查询参数
     * @return 分页查询结果
     */
    PageResult<Clazz> getPageResult(ClazzQueryParam param);

    /**
     * 新增班级
     *
     * @param clazz 班级信息
     */
    void saveClazz(Clazz clazz);

    /**
     * 修改班级
     *
     * @param clazz 班级信息
     */
    void updateClazz(Clazz clazz);

}
