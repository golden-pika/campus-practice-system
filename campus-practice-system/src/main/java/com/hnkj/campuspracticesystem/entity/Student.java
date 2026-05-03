package com.hnkj.campuspracticesystem.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

@TableName("student")
public class Student implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String major;
    
    private String school;
    
    private Integer age;
    
    private Integer graduationYear;
    
    private String personalAdvantages;
    
    private String careerExpectation;
    
    private String projectExperience;
    
    private String campusExperience;
    
    private String certificates;
    
    private Integer creditScore;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMajor() {
        return major;
    }

    public void setMajor(String major) {
        this.major = major;
    }
    
    public String getSchool() {
        return school;
    }
    
    public void setSchool(String school) {
        this.school = school;
    }
    
    public Integer getAge() {
        return age;
    }
    
    public void setAge(Integer age) {
        this.age = age;
    }
    
    public Integer getGraduationYear() {
        return graduationYear;
    }
    
    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }
    
    public String getPersonalAdvantages() {
        return personalAdvantages;
    }
    
    public void setPersonalAdvantages(String personalAdvantages) {
        this.personalAdvantages = personalAdvantages;
    }
    
    public String getCareerExpectation() {
        return careerExpectation;
    }
    
    public void setCareerExpectation(String careerExpectation) {
        this.careerExpectation = careerExpectation;
    }
    
    public String getProjectExperience() {
        return projectExperience;
    }
    
    public void setProjectExperience(String projectExperience) {
        this.projectExperience = projectExperience;
    }
    
    public String getCampusExperience() {
        return campusExperience;
    }
    
    public void setCampusExperience(String campusExperience) {
        this.campusExperience = campusExperience;
    }
    
    public String getCertificates() {
        return certificates;
    }
    
    public void setCertificates(String certificates) {
        this.certificates = certificates;
    }
    
    public Integer getCreditScore() {
        return creditScore;
    }
    
    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }
}