package com.cherrysigma.practise.service;

        import com.cherrysigma.practise.dao.StudentFavoriteCourseMapper;
        import com.cherrysigma.practise.entity.StudentFavoriteCourse;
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
                favorite.setStudentId(studentId);
                favorite.setCourseId(courseId);
                int result = studentFavoriteMapper.insert(favorite);
                return result > 0;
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