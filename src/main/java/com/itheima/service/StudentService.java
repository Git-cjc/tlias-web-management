package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;

import java.util.List;
import java.util.Map;

public interface StudentService extends IService<Student> {
    PageResult<Student> getPageResult(StudentQueryParam param);

    void saveStudent(Student student);

    Student getStudentById(Integer id);

    void updateStudent(Student student);

    void removeStudentsByIds(List<Integer> ids);

    void handleViolation(Integer id, Integer score);

    Map<String, Object> countStudentCountData();

    List<Map<String, Object>> countStudentDegreeData();
}
