package com.itheima;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.itheima.mapper.EmpMapper;
import com.itheima.pojo.Emp;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class QueryWrapperTest {
    @Autowired
    private EmpMapper empMapper;

    @Test
    public void testQueryWrapper() {
         //查询姓名包含"李"且薪资≥5000的员工ID、姓名、电话、薪资字段
         LambdaQueryWrapper<Emp> queryWrapper = new LambdaQueryWrapper<>();
         queryWrapper.like(Emp::getName, "李").ge(Emp::getSalary, 5000).select(Emp::getId, Emp::getName, Emp::getPhone, Emp::getSalary);


         List<Emp> empList = empMapper.selectList(queryWrapper);
         System.out.println(empList);

    }
    @Test
    public void testQueryWrapper2() {
        //名为李忠的员工薪资改为9000
        QueryWrapper<Emp> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", "李忠");
        Emp emp = new Emp();
        emp.setSalary(9000);
        empMapper.update(emp, queryWrapper);
    }
    @Test
    public void testUpdateWrapper(){
        UpdateWrapper<Emp> updateWrapper = new UpdateWrapper<>();
        updateWrapper.in("id", 5, 6, 7)
                .setSql("salary = salary + 2000");
        empMapper.update(updateWrapper);
    }
}
