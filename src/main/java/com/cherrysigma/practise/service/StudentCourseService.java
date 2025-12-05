package src.main.java.com.cherrysigma.practise.service;

    import src.main.java.com.cherrysigma.practise.dao.StudentCourseMapper;
    import src.main.java.com.cherrysigma.practise.dto.CourseDTO;
    import src.main.java.com.cherrysigma.practise.entity.StudentCourse;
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
            studentCourse.setStudentId(studentId);
            studentCourse.setCourseId(courseId);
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
                if (course.getCourseId().equals(courseId)) {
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
            System.out.println("Enrolled courses for student ID " + studentId + ": " + courses);
            for (StudentCourse course : courses) {
                System.out.println("Checking course ID: " + course.getCourseId());
                System.out.println("Target course ID: " + courseId);
                if (course.getCourseId() != null && course.getCourseId().equals(courseId)) {
                    return true;
                }
            }
            return false;
        }
        /**
         * 学生退出课程
         * @param studentId 学生ID
         * @param courseId 课程ID
         * @return 退课是否成功
         */
        public boolean unenrollStudent(Long studentId, Long courseId) {
            // Check if student is enrolled in the course
            if (!isStudentEnrolled(studentId, courseId)) {
                return false;
            }

            // Remove the enrollment
            int result = studentCourseMapper.deleteStudentCourseRecord(studentId, courseId);
            return result > 0;
        }
    }