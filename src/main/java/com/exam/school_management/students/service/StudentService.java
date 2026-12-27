package com.exam.school_management.students.service;

import com.exam.school_management.blood_group.model.BloodInfo;
import com.exam.school_management.blood_group.service.BloodService;
import com.exam.school_management.classes.model.ClassInfo;
import com.exam.school_management.classes.repo.ClassRepo;
import com.exam.school_management.district.model.DistrictInfo;
import com.exam.school_management.district.repo.DistrictRepo;
import com.exam.school_management.enums.Status;
import com.exam.school_management.group.model.GroupInfo;
import com.exam.school_management.group.repo.GroupRepo;
import com.exam.school_management.religion.model.ReligionInfo;
import com.exam.school_management.religion.repo.ReligionRepo;
import com.exam.school_management.scholarship.model.ScholarshipInfo;
import com.exam.school_management.scholarship.repo.ScholarshipRepo;
import com.exam.school_management.students.dto.ClassCountProjection;
import com.exam.school_management.students.dto.StudentProjos;
import com.exam.school_management.students.dto.StudentsPromoteDTO;
import com.exam.school_management.students.model.StudentImage;
import com.exam.school_management.students.repo.StudentImageRepo;
import com.exam.school_management.students.repo.StudentRepo;
import com.exam.school_management.subjects.model.SubjectInfo;
import com.exam.school_management.subjects.repo.SubjectRepo;
import com.exam.school_management.thana.model.ThanaInfo;
import com.exam.school_management.thana.repo.ThanaRepo;
import com.exam.school_management.union.model.UnionInfo;
import com.exam.school_management.union.repo.UnionRepo;
import com.exam.school_management.students.model.StudentInfo;


import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

@Service
public class StudentService {

    private final StudentRepo studentRepo;
    private final ClassRepo classRepo;
    private final DistrictRepo districtRepo;
    private final ThanaRepo thanaRepo;
    private final UnionRepo unionRepo;
    private final BloodService bloodService;
    private final ScholarshipRepo scholarshipRepo;
    private final GroupRepo groupRepo;
    private final ReligionRepo religionRepo;
    private final SubjectRepo subjectRepo;
    private final StudentImageRepo studentImageRepo;

    private final String UPLOAD_DIR = "D:/projects/school_management/student-photos/";

    public StudentService(StudentRepo studentRepo, ClassRepo classRepo,
                          DistrictRepo districtRepo, ThanaRepo thanaRepo, UnionRepo unionRepo, BloodService bloodService, ScholarshipRepo scholarshipRepo, GroupRepo groupRepo, ReligionRepo religionRepo, SubjectRepo subjectRepo, StudentImageRepo studentImageRepo) {
        this.studentRepo = studentRepo;
        this.classRepo = classRepo;
        this.districtRepo = districtRepo;
        this.thanaRepo = thanaRepo;
        this.unionRepo = unionRepo;
        this.bloodService = bloodService;
        this.scholarshipRepo = scholarshipRepo;
        this.groupRepo = groupRepo;
        this.religionRepo = religionRepo;
        this.subjectRepo = subjectRepo;
        this.studentImageRepo = studentImageRepo;
    }

    public ClassInfo getClassById(Long classId) {
        return classRepo.findById(classId).orElse(null);
    }

    public List<StudentInfo> getAllStudent() {
        return studentRepo.findAllByOrderByRollAsc();
    }

    public StudentInfo getStudentByRollClassAndAcademicYear(Long roll, Long classId, Long year) {
        return studentRepo.findByRollAndClassInfoIdAndAcademicYear(roll, classId, year);
    }

    public String getNextClassSerial(Long academicYear, Long classId) {
        return studentRepo.getNextClassSerial(academicYear, classId);
    }

    public StudentInfo doSaveStudent(StudentInfo entity) {
        return studentRepo.save(entity);
    }

    public StudentInfo findByStuUniqueIdAndAcademicYear(String uId, Long academicYear) {
        return studentRepo.findByStuUniqueIdAndAcademicYear(uId, academicYear);
    }
    /*public StudentInfo findById(Long id) {
        return studentRepo.findById(id).orElse(null);
    }*/

    public StudentInfo updateStudent(String uId, Long academicYear, MultipartFile image, String studentName, Date stuDOB, String father,
                                     String fatherNID,
                                     String mother, String motherNID, String mobile, Long classId, Long roll, Long bloodId,
                                     Long districtCode,
                                     Long thanaCode,
                                     Long unionCode,
                                     String village, String boardRegNo,
                                     String birthRegNo, Long groupId, Long optionalId, Long religionId, Long scholarshipId, BigDecimal tuitionFeesFacilities, boolean isActive, String guardianName, String guardianMobile,
                                     String guardianAddress) throws RuntimeException, IOException {

        // 1. Verify that the targeting profile record exists
        StudentInfo existingStudent = studentRepo.findByStuUniqueIdAndAcademicYear(uId, academicYear);
        if (existingStudent == null) {
            throw new RuntimeException("Student record not found for the provided ID and Academic Year.");
        }

        // 2. Resolve ClassInfo Entity
        ClassInfo classInfo = classRepo.findById(classId)
                .orElseThrow(() -> new RuntimeException("The selected Class ID context does not exist."));

        Long admissionTest = Status.ADMISSION.getValue().longValue();

        // 3. Business Rule Validation
        if (roll == null && !admissionTest.equals(classId)) {
            throw new RuntimeException("Roll number is required for the chosen academic class standard selection.");
        }

        BloodInfo bloodInfo = bloodId != null ? bloodService.findById(bloodId).orElse(null) : null;
        DistrictInfo districtInfo = districtCode != null ? districtRepo.findById(districtCode).orElse(null) : null;
        ThanaInfo thanaInfo = thanaCode != null ? thanaRepo.findById(thanaCode).orElse(null) : null;
        UnionInfo unionInfo = unionCode != null ? unionRepo.findById(unionCode).orElse(null) : null;
        ScholarshipInfo scholarshipInfo = scholarshipId != null ? scholarshipRepo.findById(scholarshipId).orElse(null) : null;
        GroupInfo groupInfo = groupId != null ? groupRepo.findById(groupId).orElse(null) : null;
        SubjectInfo subjectInfo = optionalId != null ? subjectRepo.findById(optionalId).orElse(null) : null;
        ReligionInfo religionInfo = religionId != null ? religionRepo.findById(religionId).orElse(null) : null;

        // 5. Update properties
        existingStudent.setStudentName(studentName);
        existingStudent.setStuDOB(stuDOB);
        existingStudent.setFather(father);
        existingStudent.setFatherNID(fatherNID);
        existingStudent.setMother(mother);
        existingStudent.setMotherNID(motherNID);
        existingStudent.setMobile(mobile);
        existingStudent.setClassInfo(classInfo);
        existingStudent.setRoll(roll);
        existingStudent.setBloodInfo(bloodInfo);
        existingStudent.setDistrictInfo(districtInfo);
        existingStudent.setThanaInfo(thanaInfo);
        existingStudent.setUnionInfo(unionInfo);
        existingStudent.setScholarshipInfo(scholarshipInfo);
        existingStudent.setVillage(village);
        existingStudent.setBoardRegNo(boardRegNo);
        existingStudent.setBirthRegNo(birthRegNo);
        existingStudent.setGroupInfo(groupInfo);
        existingStudent.setSubjectInfo(subjectInfo);
        existingStudent.setReligionInfo(religionInfo);
        existingStudent.setGuardianName(guardianName);
        existingStudent.setGuardianMobile(guardianMobile);
        existingStudent.setGuardianAddress(guardianAddress);

        if (tuitionFeesFacilities != null) {
            existingStudent.setTuitionFeesFacilities(tuitionFeesFacilities);
        }

        Optional.ofNullable(isActive).ifPresent(existingStudent::setIsActive);

        // 6. Image Management Block (Updated for StudentImage Entity)
        if (image != null && !image.isEmpty()) {
            try {
                StudentImage studentImage = studentImageRepo.findByStuUniqueId(existingStudent.getStuUniqueId());
                if (studentImage == null) {
                    studentImage = new StudentImage();
                    studentImage.setStuUniqueId(existingStudent.getStuUniqueId());
                }
                studentImage.setImageData(image.getBytes());
                studentImageRepo.save(studentImage);
            } catch (IOException e) {
                throw new RuntimeException("Failed to process student image bytes: " + e.getMessage());
            }
        }

        // 7. Save changes
        try {
            return studentRepo.save(existingStudent);
        } catch (Exception dbException) {
            throw new RuntimeException("Database level transaction error encountered: " + dbException.getMessage());
        }
    }


    @Transactional
    public Optional<StudentInfo> deleteStudentAndOnlyImage(String uId, Long academicYear) {
        // 1. Fetch student data to identify the exact filename
        StudentInfo student = studentRepo.findByStuUniqueIdAndAcademicYear(uId, academicYear);

        studentRepo.delete(student);
        studentImageRepo.deleteByStuUniqueId(uId);

        // 3. Delete only the image file, leaving the folder alone
       // deleteSpecificImage(student.getStuUniqueId(), student.getFileName());
        return null;
    }

    private void deleteSpecificImage(String stuUniqueId, String fileName) {
        // Guard clause: If there's no filename recorded, do nothing
        if (fileName == null || fileName.trim().isEmpty()) {
            return;
        }

        try {
            // Base folder path: D:/projects/school_management/student-photos/
            Path studentFolderPath = Paths.get(UPLOAD_DIR, stuUniqueId);
            // Target file path: D:/projects/school_management/student-photos/{stuUniqueId}/{fileName}
            Path imageFilePath = studentFolderPath.resolve(fileName);

            // 1. Verify and delete the specific image file physically
            if (Files.exists(imageFilePath)) {
                Files.delete(imageFilePath);
                System.out.println("Successfully deleted file: " + imageFilePath.toAbsolutePath());
            }

            // 2. Check if the subfolder exists and is now empty
            if (Files.exists(studentFolderPath) && Files.isDirectory(studentFolderPath)) {
                try (Stream<Path> entries = Files.list(studentFolderPath)) {
                    // If there are no files left inside the directory, delete the folder
                    if (!entries.findFirst().isPresent()) {
                        Files.delete(studentFolderPath);
                        System.out.println("Successfully deleted empty subfolder: " + studentFolderPath.toAbsolutePath());
                    } else {
                        System.out.println("Subfolder is not empty (contains other files), keeping it alive.");
                    }
                }
            }

        } catch (IOException e) {
            // Log file exceptions gracefully without breaking the database transaction
            System.err.println("Error during file/folder cleanup for student " + stuUniqueId + ": " + e.getMessage());
        }
    }

    public List<StudentInfo> getAllStudentByAcademicYear(Long academicYear){
        return studentRepo.findAllByAcademicYearAndScholarshipInfoScholarshipIdIsNullAndIsActiveTrue(academicYear);
    }


    public List<StudentInfo> getAllActiveStudent(Long academicYear){
        return studentRepo.findAllByAcademicYearAndIsActiveTrue(academicYear);
    }

    public Optional<StudentInfo> findByUniqueId(String stuUnique){
       return studentRepo.findByStuUniqueId(stuUnique);
    }

    public List<StudentInfo> getAllStudentByClassId(Long classId){
        return studentRepo.findAllByClassInfo_Id(classId);
    }

    public Optional<StudentInfo> findById(Long id){
        return studentRepo.findById(id);
    }


    public List<StudentInfo> findByClassAndGroup(Long classId, Long groupId,Long year){
        return studentRepo.findByClassAndGroup(classId,groupId,year);
    }

    public List<StudentProjos> getStudentContractList(Long classParam,Long yearParam){
       return studentRepo.getStudentContactlist(classParam,yearParam);
    }

    public List<StudentProjos> getStudentsByOptionalId(Long classId, Long optionalId, Long year){
        return studentRepo.getStudentsByOptionalSubject(classId,optionalId,year);
    }

    public List<StudentInfo> studentsPromote(List<StudentsPromoteDTO> dtos){
        List<StudentInfo> list = new ArrayList<>();
        for (StudentsPromoteDTO dto : dtos){
            StudentInfo entity = new StudentInfo();
            StudentInfo findData = studentRepo.findById(dto.getId()).get();
            entity.setStuUniqueId(findData.getStuUniqueId());
            entity.setStudentName(findData.getStudentName());
            entity.setStuDOB(findData.getStuDOB());
            entity.setFather(findData.getFather());
            entity.setFatherNID(findData.getFatherNID());
            entity.setMother(findData.getMother());
            entity.setMotherNID(findData.getMotherNID());
            entity.setMobile(findData.getMobile());
            entity.setAcademicYear(dto.getAcademicYear());
            entity.setPromoteBy(dto.getPromoteClassId());

            if(findData.getBloodInfo() !=null && findData.getBloodInfo().getBloodId() !=null){
                entity.setBloodInfo(new BloodInfo(findData.getBloodInfo().getBloodId()));
            }

            if(findData.getReligionInfo() !=null && findData.getReligionInfo().getId() !=null){
                entity.setReligionInfo(new ReligionInfo(findData.getReligionInfo().getId()));

            }
            entity.setBirthRegNo(findData.getBirthRegNo());
            entity.setDistrictInfo(new DistrictInfo(findData.getDistrictInfo().getDistrictCode()));
            entity.setThanaInfo(new ThanaInfo(findData.getThanaInfo().getThanaCode()));
            entity.setUnionInfo(new UnionInfo(findData.getUnionInfo().getUnionCode()));
            entity.setVillage(findData.getVillage());
            if (dto.getPromoteClassId() !=null){
                entity.setClassInfo(new ClassInfo(dto.getPromoteClassId()));
            }

            if(findData.getGroupInfo() !=null && findData.getGroupInfo().getId() !=null){
                entity.setGroupInfo(new GroupInfo(findData.getGroupInfo().getId()));
            }

            if(findData.getSubjectInfo() !=null && findData.getSubjectInfo().getId() !=null) {
                entity.setSubjectInfo(new SubjectInfo(findData.getSubjectInfo().getId()));
            }
            entity.setRoll(dto.getNewRoll());
            entity.setBoardRegNo(findData.getBoardRegNo());

            // FIXED NULL CHECK HERE
            if(findData.getScholarshipInfo() != null && findData.getScholarshipInfo().getScholarshipId() != null){
                entity.setScholarshipInfo(new ScholarshipInfo(findData.getScholarshipInfo().getScholarshipId()));
            }

            entity.setTuitionFeesFacilities(findData.getTuitionFeesFacilities());
            entity.setIsActive(findData.getIsActive());
            entity.setGuardianName(findData.getGuardianName());
            entity.setGuardianMobile(findData.getGuardianMobile());
            entity.setGuardianAddress(findData.getGuardianAddress());
            entity.setFileName(findData.getFileName());
            list.add(entity);
        }
        return studentRepo.saveAll(list);
    }

    public List<StudentInfo> getStudentListTestimonial(Long classId, Long academicYear){
        return studentRepo.findAllByClassInfoIdAndAcademicYearOrderByRollAsc(classId,academicYear);
    }

    public List<StudentProjos> getStudentNames(Long classId, Long academicYear){
        return studentRepo.getStuNamesByClassIdAndAcademicYear(classId,academicYear);
    }

    public List<StudentProjos> getActiveStudents(){
        return studentRepo.getActiveStudents();
    }

    public List<ClassCountProjection> countStudentsByYear(Long year, boolean onlyActive) {
        return studentRepo.countStudentsByYear(year, onlyActive);
    }

    public List<ClassCountProjection> countStudentsByYearRange(Long startYear, Long endYear, boolean onlyActive) {
        if (startYear == null && endYear == null) {
            return List.of();
        }
        Long low = (startYear != null && endYear != null)
                ? Math.min(startYear, endYear)
                : (startYear != null ? startYear : endYear);
        Long high = (startYear != null && endYear != null)
                ? Math.max(startYear, endYear)
                : low;
        return studentRepo.countStudentsByYearRange(low, high, onlyActive);
    }

    public List<Long> getAcademicYears() {
        return studentRepo.findDistinctAcademicYears();
    }



}