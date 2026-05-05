package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.mapper.StudentMapper;
import com.itheima.pojo.Clazz;
import com.itheima.pojo.PageResult;
import com.itheima.pojo.Student;
import com.itheima.pojo.StudentQueryParam;
import com.itheima.service.ClazzService;
import com.itheima.service.StudentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {
    @Autowired
    private ClazzService clazzService;

    @Override
    public PageResult<Student> getPageResult(StudentQueryParam param) {
        Page<Student> page = new Page<>(param.getPage(), param.getPageSize());
        page.addOrder(OrderItem.desc("update_time"));

        page = lambdaQuery()
                .like(param.getName() != null && !param.getName().isEmpty(), Student::getName, param.getName())
                .eq(param.getDegree() != null, Student::getDegree, param.getDegree())
                .eq(param.getClazzId() != null, Student::getClazzId, param.getClazzId())
                .page(page);

        fillClazzName(page.getRecords());
        return new PageResult<>(page.getTotal(), page.getRecords());
    }

    @Override
    public void saveStudent(Student student) {
        LocalDateTime now = LocalDateTime.now();
        student.setCreateTime(now);
        student.setUpdateTime(now);
        if (student.getViolationCount() == null) {
            student.setViolationCount((short) 0);
        }
        if (student.getViolationScore() == null) {
            student.setViolationScore((short) 0);
        }
        save(student);
    }

    @Override
    public Student getStudentById(Integer id) {
        Student student = getById(id);
        if (student != null) {
            fillClazzName(List.of(student));
        }
        return student;
    }

    @Override
    public void updateStudent(Student student) {
        student.setUpdateTime(LocalDateTime.now());
        updateById(student);
    }

    @Override
    public void removeStudentsByIds(List<Integer> ids) {
        removeBatchByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleViolation(Integer id, Integer score) {
        Student student = getById(id);
        if (student == null) {
            return;
        }

        int violationCount = student.getViolationCount() == null ? 0 : student.getViolationCount();
        int violationScore = student.getViolationScore() == null ? 0 : student.getViolationScore();
        student.setViolationCount((short) (violationCount + 1));
        student.setViolationScore((short) (violationScore + score));
        student.setUpdateTime(LocalDateTime.now());
        updateById(student);
    }

    @Override
    public Map<String, Object> countStudentCountData() {
        Map<Integer, Long> studentCountMap = listMaps(new QueryWrapper<Student>()
                .select("clazz_id", "count(*) as value")
                .groupBy("clazz_id")).stream()
                .filter(item -> item.get("clazz_id") != null)
                .collect(Collectors.toMap(
                        item -> ((Number) item.get("clazz_id")).intValue(),
                        item -> ((Number) item.get("value")).longValue()
                ));

        List<Clazz> clazzList = clazzService.lambdaQuery()
                .orderByAsc(Clazz::getId)
                .list();

        List<String> clazzNameList = new ArrayList<>();
        List<Long> dataList = new ArrayList<>();
        clazzList.forEach(clazz -> {
            clazzNameList.add(clazz.getName());
            dataList.add(studentCountMap.getOrDefault(clazz.getId(), 0L));
        });

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("clazzList", clazzNameList);
        result.put("dataList", dataList);
        return result;
    }

    @Override
    public List<Map<String, Object>> countStudentDegreeData() {
        Map<Integer, Long> degreeCountMap = listMaps(new QueryWrapper<Student>()
                .select("degree", "count(*) as value")
                .groupBy("degree")).stream()
                .filter(item -> item.get("degree") != null)
                .collect(Collectors.toMap(
                        item -> ((Number) item.get("degree")).intValue(),
                        item -> ((Number) item.get("value")).longValue()
                ));

        LinkedHashMap<Integer, String> degreeNameMap = new LinkedHashMap<>();
        degreeNameMap.put(1, "初中");
        degreeNameMap.put(2, "高中");
        degreeNameMap.put(3, "大专");
        degreeNameMap.put(4, "本科");
        degreeNameMap.put(5, "硕士");
        degreeNameMap.put(6, "博士");

        List<Map<String, Object>> result = new ArrayList<>();
        degreeNameMap.forEach((degree, degreeName) -> {
            Long count = degreeCountMap.getOrDefault(degree, 0L);
            if (count > 0) {
                Map<String, Object> item = new LinkedHashMap<>();
                item.put("name", degreeName);
                item.put("value", count);
                result.add(item);
            }
        });
        return result;
    }

    private void fillClazzName(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return;
        }

        Map<Integer, String> clazzNameMap = clazzService.listByIds(students.stream()
                        .map(Student::getClazzId)
                        .filter(Objects::nonNull)
                        .distinct()
                        .collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(Clazz::getId, Clazz::getName, (left, right) -> left, LinkedHashMap::new));

        students.forEach(student -> student.setClazzName(clazzNameMap.get(student.getClazzId())));
    }
}
