package com.exam.school_management.students.repo;

import com.exam.school_management.leave_management.dto.LeaveRequestProjos;
import com.exam.school_management.students.dto.ClassCountProjection;
import com.exam.school_management.students.dto.StudentProjos;
import com.exam.school_management.students.model.StudentInfo;
import org.springframework.data.jpa.repository.EntityGraph; // <-- ADD THIS IMPORT
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepo extends JpaRepository<StudentInfo, Long> {

    // 🎯 FIXED: Overriding findById to force eager-loading of all relational dropdown data

    @Override
    @EntityGraph(attributePaths = {"classInfo", "districtInfo", "thanaInfo", "unionInfo"})
    Optional<StudentInfo> findById(Long id);

    // 1. Spring will auto-generate the select query based on this name!
    StudentInfo findByRollAndClassInfoIdAndAcademicYear(Long roll, Long classId, Long academicYear);

    // 2. This is your existing custom query for the 3-digit class serial tracking engine
    @Query(value = "SELECT LPAD((COALESCE(MAX(CAST(RIGHT(stu_unique_id, 3) AS INTEGER)), 0) + 1)::TEXT, 3, '0') " +
            "FROM student_info " +
            "WHERE academic_year = :academicYear AND class_id = :classId", nativeQuery = true)
    String getNextClassSerial(@Param("academicYear") Long academicYear, @Param("classId") Long classId);

    @Transactional
    Optional<StudentInfo> deleteByStuUniqueIdAndAcademicYear(String stuUniqueId, Long academicYear);

   StudentInfo findByStuUniqueIdAndAcademicYear(String stuUniqueId, Long academicYear);

   Optional<StudentInfo> findByStuUniqueId(String uId);

    List<StudentInfo> findAllByOrderByRollAsc();

    List<StudentInfo> findAllByAcademicYearAndScholarshipInfoScholarshipIdIsNullAndIsActiveTrue(Long academicYear);

    List<StudentInfo> findAllByAcademicYearAndIsActiveTrue(Long academicYear);

    List<StudentInfo>findAllByClassInfo_Id(Long classId);


    @Query("SELECT s FROM StudentInfo s WHERE s.classInfo.id = :classId AND (:groupId IS NULL OR s.groupInfo.id = :groupId) and s.academicYear =:year ORDER BY s.roll ASC")
    List<StudentInfo> findByClassAndGroup(@Param("classId") Long classId, @Param("groupId") Long groupId, @Param("year") Long year);


    @Query("SELECT new com.exam.school_management.students.dto.StudentProjos(" +
            "p.classInfo.className, " +
            "p.roll, " +
            "p.studentName, " +
            "p.father, " +
            "p.mobile, " +
            "p.guardianName, " +
            "p.guardianMobile, " +
            "p.village, " +
            "p.academicYear) " +
            "FROM StudentInfo p WHERE p.classInfo.id = :classId AND p.academicYear = :academicYear " +
            "ORDER BY p.roll ASC")
    List<StudentProjos> getStudentContactlist(
            @Param("classId") Long classId,
            @Param("academicYear") Long academicYear
    );

    @Query("select new com.exam.school_management.students.dto.StudentProjos(s.id,s.roll, s.studentName,s.groupInfo.groupName) from StudentInfo s where s.classInfo.id =:classId and s.subjectInfo.id = :optionalId and s.academicYear = :year order by s.roll asc ")
    List<StudentProjos> getStudentsByOptionalSubject(@Param("classId") Long classId,@Param("optionalId") Long optionalId, @Param("year") Long year);


    List<StudentInfo> findAllByClassInfoIdAndAcademicYearOrderByRollAsc(Long classId, Long academicYear);

    List<StudentInfo> findAllByIdInOrderByRollAsc(List<Long> ids);


    @Query("SELECT new com.exam.school_management.students.dto.StudentProjos(s.id,s.studentName,s.roll,s.classInfo.className) " +
            "FROM StudentInfo s " +
            "WHERE s.classInfo.id = :classId " +
            "AND s.academicYear = :academicYear")
    List<StudentProjos> getStuNamesByClassIdAndAcademicYear(
            @Param("classId") Long classId,
            @Param("academicYear") Long academicYear
    );

    @Query("SELECT new com.exam.school_management.students.dto.StudentProjos(s.id, s.studentName, s.roll, s.classInfo.className) " +
            "FROM StudentInfo s " +
            "WHERE s.isActive = true "
           )
    List<StudentProjos> getActiveStudents(
    );


    @Query("""
    SELECT s.academicYear AS academicYear,
           c.id AS classId,
           c.className AS className,
           g.id AS groupId,
           COALESCE(g.groupName, 'General') AS groupName,
           COUNT(s.id) AS studentCount
    FROM StudentInfo s
    JOIN s.classInfo c
    LEFT JOIN s.groupInfo g
    WHERE s.academicYear = :year
      AND (:onlyActive = false OR COALESCE(s.isActive, false) = true)
    GROUP BY s.academicYear, c.id, c.className, g.id, g.groupName
    ORDER BY c.id ASC, g.id ASC
    """)
    List<ClassCountProjection> countStudentsByYear(
            @Param("year") Long year,
            @Param("onlyActive") boolean onlyActive
    );

    @Query("""
    SELECT s.academicYear AS academicYear,
           c.id AS classId,
           c.className AS className,
           g.id AS groupId,
           COALESCE(g.groupName, 'General') AS groupName,
           COUNT(s.id) AS studentCount
    FROM StudentInfo s
    JOIN s.classInfo c
    LEFT JOIN s.groupInfo g
    WHERE s.academicYear BETWEEN :startYear AND :endYear
      AND (:onlyActive = false OR COALESCE(s.isActive, false) = true)
    GROUP BY s.academicYear, c.id, c.className, g.id, g.groupName
    ORDER BY s.academicYear ASC, c.id ASC, g.id ASC
    """)
    List<ClassCountProjection> countStudentsByYearRange(
            @Param("startYear") Long startYear,
            @Param("endYear") Long endYear,
            @Param("onlyActive") boolean onlyActive
    );

    @Query("""
    SELECT DISTINCT s.academicYear
    FROM StudentInfo s
    WHERE s.academicYear IS NOT NULL
    ORDER BY s.academicYear DESC
    """)
    List<Long> findDistinctAcademicYears();



}