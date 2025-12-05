package src.main.java.com.cherrysigma.practise.service;

        import src.main.java.com.cherrysigma.practise.dao.StudentFavoriteCourseMapper;
        import src.main.java.com.cherrysigma.practise.dto.CourseDTO;
        import src.main.java.com.cherrysigma.practise.entity.StudentFavoriteCourse;
        import org.springframework.beans.factory.annotation.Autowired;
        import org.springframework.stereotype.Service;

        import java.util.List;

        @Service
        public class StudentFavoriteService {

            @Autowired
            private StudentFavoriteCourseMapper studentFavoriteMapper;

            // Add a course to favorites
            public boolean addFavorite(Long studentId, Long courseId) {
                StudentFavoriteCourse favorite = new StudentFavoriteCourse();
                favorite.setStudent_id(studentId);
                favorite.setCourse_id(courseId);
                int result = studentFavoriteMapper.insert(favorite);
                return result > 0;
            }

            public List<CourseDTO> getFavoriteCoursesWithDetails(Long studentId) {
                return studentFavoriteMapper.selectFavoriteCoursesWithDetailsByStudentId(studentId);
            }

            public boolean isCourseFavorited(Long studentId, Long courseId) {
                List<StudentFavoriteCourse> favorites = studentFavoriteMapper.selectByStudentId(studentId);
                return favorites.stream()
                        .anyMatch(favorite -> favorite.getCourse_id().equals(courseId));
            }

            // Remove a course from favorites
            public boolean removeFavorite(Long studentId, Integer courseId) {
                int result = studentFavoriteMapper.deleteByStudentAndCourse(studentId, courseId);
                return result > 0;
            }

            // Get all favorite courses for a student
            public List<StudentFavoriteCourse> getFavoritesByStudent(Long studentId) {
                return studentFavoriteMapper.selectByStudentId(studentId);
            }


        }