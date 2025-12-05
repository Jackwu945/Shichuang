package src.main.java.com.cherrysigma.practise.service;

import src.main.java.com.cherrysigma.practise.dao.CourseMapper;
import src.main.java.com.cherrysigma.practise.dao.StudentCourseMapper;
import src.main.java.com.cherrysigma.practise.dao.StudentFavoriteCourseMapper;
import src.main.java.com.cherrysigma.practise.dao.UserMapper;
import src.main.java.com.cherrysigma.practise.dto.CourseDTO;
import src.main.java.com.cherrysigma.practise.entity.Course;
import src.main.java.com.cherrysigma.practise.entity.User;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CourseService {
    @Autowired
    private final CourseMapper courseMapper;
    @Autowired
    private final UserMapper userMapper;
    @Autowired
    private StudentCourseMapper studentCourseMapper;
    @Autowired
    private StudentFavoriteCourseMapper studentFavoriteMapper;

    @Autowired
    public CourseService(CourseMapper courseMapper, UserMapper userMapper) {
        this.courseMapper = courseMapper;
        this.userMapper = userMapper;
    }

    /**
     * 获取所有课程
     */
    public List<CourseDTO> getAllCourses() {
        List<Course> courses = courseMapper.selectAll();
        return courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有活跃的课程
     */
    public List<CourseDTO> getActiveCourses() {
        List<Course> courses = courseMapper.selectActiveOnly();
        return courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据ID获取课程
     */
    public Optional<CourseDTO> getCourseById(Integer id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Optional.empty();
        }
        CourseDTO courseDTO = convertToDTO(course);

        // Get enrollment count
        int enrolledCount = studentCourseMapper.countStudentsByCourseId(course.getId());
        courseDTO.setEnrolledCount(enrolledCount);

        // Get favorite count
        int favoriteCount = studentFavoriteMapper.countFavoritesByCourseId(course.getId());
        courseDTO.setFavoriteCount(favoriteCount);

        return Optional.of(courseDTO);
    }

    /**
     * 根据课程编号获取课程
     */
    @Transactional
    public Optional<CourseDTO> getCourseByCourseCode(String courseCode) {
        Course course = courseMapper.selectByCourseCode(courseCode);
        if (course == null) {
            return Optional.empty();
        }

        CourseDTO courseDTO = convertToDTO(course);

        // Get enrollment count
        int enrolledCount = studentCourseMapper.countStudentsByCourseId(course.getId());
        courseDTO.setEnrolledCount(enrolledCount);

        // Get favorite count
        int favoriteCount = studentFavoriteMapper.countFavoritesByCourseId(course.getId());
        courseDTO.setFavoriteCount(favoriteCount);

        return Optional.of(courseDTO);
    }

    /**
     * 根据教师ID获取课程
     */
    public List<CourseDTO> getCoursesByTeacher(Integer teacherId) {
        List<Course> courses = courseMapper.selectByTeacherId(teacherId);
        return courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据学期获取课程
     */
    public List<CourseDTO> getCoursesBySemester(String semester) {
        List<Course> courses = courseMapper.selectBySemester(semester);
        return courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 搜索课程
     */
    public List<CourseDTO> searchCourses(String keyword) {
        List<Course> courses = courseMapper.search(keyword);
        return courses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * 创建课程
     */
    @Transactional
    public CourseDTO createCourse(CourseDTO courseDTO) {
        Course course = new Course();
        updateCourseFromDTO(course, courseDTO);
        courseMapper.insert(course);
        return convertToDTO(course);
    }

    /**
     * 更新课程
     */
    @Transactional
    public Optional<CourseDTO> updateCourse(Integer id, CourseDTO courseDTO) {
        Course existingCourse = courseMapper.selectById(id);
        if (existingCourse == null) {
            return Optional.empty();
        }

        updateCourseFromDTO(existingCourse, courseDTO);
        courseMapper.update(existingCourse);
        return Optional.of(convertToDTO(existingCourse));
    }

    /**
     * 删除课程
     */
    @Transactional
    public boolean deleteCourse(Integer id) {
        System.out.println(id);
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return false;
        }

        return courseMapper.delete(id) > 0;
    }

    /**
     * 停用课程
     */
    @Transactional
    public Optional<CourseDTO> deactivateCourse(Integer id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Optional.empty();
        }

        courseMapper.updateStatus(id, false);
        course.setIsActive(false);
        return Optional.of(convertToDTO(course));
    }

    /**
     * 激活课程
     */
    @Transactional
    public Optional<CourseDTO> activateCourse(Integer id) {
        Course course = courseMapper.selectById(id);
        if (course == null) {
            return Optional.empty();
        }

        courseMapper.updateStatus(id, true);
        course.setIsActive(true);
        return Optional.of(convertToDTO(course));
    }

    /**
     * 检查课程编号是否已存在
     */
    public boolean isCourseCodeExists(String courseCode) {
        return courseMapper.countByCourseCode(courseCode) > 0;
    }

    /**
     * Check if a user is the teacher of a specific course
     *
     * @param userId The ID of the user to check
     * @param courseId The ID of the course
     * @return true if the user is the teacher of the course, false otherwise
     */
    public boolean isUserTeacherOfCourse(Integer userId, Integer courseId) {
        Optional<CourseDTO> course = getCourseById(courseId);

        if (!(course.isEmpty())) {
            return course.get().getTeacherId().equals(userId);
        }

        return false;
    }

    /**
     * 将Course实体转换为CourseDTO
     */
    private CourseDTO convertToDTO(Course course) {
        CourseDTO dto = new CourseDTO();
        BeanUtils.copyProperties(course, dto);
        dto.setId(course.getId());  // Make sure this is included
        dto.setCourseCode(course.getCourseCode());

        // 获取教师姓名
        if (course.getTeacherId() != null) {
            User teacher = userMapper.selectById(course.getTeacherId());
            if (teacher != null) {
                dto.setTeacherName(teacher.getUsername());
            }
        }

        return dto;
    }

    /**
     * 根据DTO更新Course实体
     */
    private void updateCourseFromDTO(Course course, CourseDTO dto) {
        course.setCourseCode(dto.getCourseCode());
        course.setCourseName(dto.getCourseName());
        course.setTeacherId(dto.getTeacherId());
        course.setCredit(dto.getCredit() != null ? dto.getCredit() : 2);
        course.setCapacity(dto.getCapacity() != null ? dto.getCapacity() : 50);
        course.setSchedule(dto.getSchedule());
        course.setLocation(dto.getLocation());
        course.setSemester(dto.getSemester());
        course.setDescription(dto.getDescription());
        course.setIsActive(dto.getIsActive() != null ? dto.getIsActive() : true);
        course.setImageUrl(dto.getImageUrl()); // Make sure this is called
        course.setBook(dto.getBook());
    }
}
