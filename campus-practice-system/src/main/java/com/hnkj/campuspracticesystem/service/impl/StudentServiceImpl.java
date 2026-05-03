package com.hnkj.campuspracticesystem.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hnkj.campuspracticesystem.entity.Student;
import com.hnkj.campuspracticesystem.mapper.StudentMapper;
import com.hnkj.campuspracticesystem.service.StudentService;
import org.springframework.stereotype.Service;

@Service
public class StudentServiceImpl extends ServiceImpl<StudentMapper, Student> implements StudentService {
}
