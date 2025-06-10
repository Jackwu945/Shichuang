package com.cherrysigma.practise.service;

    import com.cherrysigma.practise.dao.StudentCourseMapper;
    import com.cherrysigma.practise.dto.CourseDTO;
    import com.cherrysigma.practise.entity.StudentCourse;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.stereotype.Service;

    import java.util.List;

    @Service
    public class StudentCourseService {

        @Autowired
        private StudentCourseMapper studentCourseMapper;

        // Add a course for a student
        public boolean enrollStudent(Long studentId, Long courseId) {
            StudentCourse studentCourse = new StudentCourse();
            studentCourse.setStudent_id(studentId);
            studentCourse.setCourse_id(courseId);
            studentCourse.setStatus("active"); // Example status
            int result = studentCourseMapper.insert(studentCourse);
            return result > 0;
        }

        public List<CourseDTO> getEnrolledCoursesWithDetails(Long studentId) {
            return studentCourseMapper.selectCoursesWithDetailsByStudentId(studentId);
        }

        // Remove a course for a student
        public boolean removeStudentCourse(Long studentId, Long courseId) {
            List<StudentCourse> courses = studentCourseMapper.selectByStudentId(studentId);
            for (StudentCourse course : courses) {
                if (course.getCourse_id().equals(courseId)) {
                    int result = studentCourseMapper.deleteById(course.getId());
                    return result > 0;
                }
            }
            return false;
        }

        // Get all courses for a student
        public List<StudentCourse> getStudentCourses(Long studentId) {
            return studentCourseMapper.selectByStudentId(studentId);
        }

        // Check if a student is enrolled in a specific course
        public boolean isStudentEnrolled(Long studentId, Long courseId) {
            List<StudentCourse> courses = studentCourseMapper.selectByStudentId(studentId);
            for (StudentCourse course : courses) {
                if (course.getCourse_id() != null && course.getCourse_id().equals(courseId)) {
                    return true;
                }
            }
            return false;
        }
    }