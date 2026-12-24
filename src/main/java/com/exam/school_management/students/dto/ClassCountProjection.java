package com.exam.school_management.students.dto;

public interface ClassCountProjection {
    Long getAcademicYear();
    Long getClassId();
    String getClassName();
    Long getGroupId();
    String getGroupName();
    Long getStudentCount();
}