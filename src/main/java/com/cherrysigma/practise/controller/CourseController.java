package com.cherrysigma.practise.controller;

        import com.cherrysigma.practise.dto.CourseDTO;
        import com.cherrysigma.practise.vo.ResultVO;
        import com.cherrysigma.practise.service.CourseService;
        import org.springframework.beans.factory.annotation.Autowired;
        import org.springframework.http.ResponseEntity;
        import org.springframework.validation.annotation.Validated;
        import org.springframework.web.bind.annotation.*;

        import java.util.List;
        import java.util.Optional;

        import static com.cherrysigma.practise.util.JwtUtil.getUserIdFromToken;

@RestController
        @RequestMapping("/api/courses")
        public class CourseController {

            private final CourseService courseService;

            @Autowired
            public CourseController(CourseService courseService) {
                this.courseService = courseService;
            }

            @GetMapping("/all")
            public ResponseEntity<ResultVO<List<CourseDTO>>> getAllCourses() {
                List<CourseDTO> courses = courseService.getAllCourses();
                return ResponseEntity.ok(ResultVO.success(courses));
            }

            @GetMapping("/active")
            public ResponseEntity<ResultVO<List<CourseDTO>>> getActiveCourses() {
                List<CourseDTO> courses = courseService.getActiveCourses();
                return ResponseEntity.ok(ResultVO.success(courses));
            }

            @GetMapping("/detail/{courseId}")
            public ResponseEntity<ResultVO<CourseDTO>> getCourseById(@PathVariable Integer courseId) {
                Optional<CourseDTO> course = courseService.getCourseById(courseId);
                if (course.isPresent()) {
                    return ResponseEntity.ok(ResultVO.success(course.get()));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }

        @GetMapping("/is-teacher/{courseId}")
        public ResponseEntity<ResultVO<Boolean>> isCurrentUserTeacherOfCourse(
                @PathVariable Integer courseId,
                @RequestHeader("Authorization") String token) {

            // Extract user ID from token
            Integer userId = getUserIdFromToken(token);
            if (userId == null) {
                return ResponseEntity.status(401).body(ResultVO.fail("未授权访问", errors));
            }

            // Check if this user is the teacher of the specified course
            boolean isTeacher = courseService.isUserTeacherOfCourse(userId, courseId);

            return ResponseEntity.ok(ResultVO.success(isTeacher));
        }

            @GetMapping("/by-code")
            public ResponseEntity<ResultVO<CourseDTO>> getCourseByCourseCode(@RequestParam String courseCode) {
                Optional<CourseDTO> course = courseService.getCourseByCourseCode(courseCode);
                if (course.isPresent()) {
                    return ResponseEntity.ok(ResultVO.success(course.get()));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }

            @GetMapping("/taught")
            public ResponseEntity<ResultVO<List<CourseDTO>>> getCoursesTaughtByCurrentUser(
                    @RequestHeader("Authorization") String token) {
                // Extract user/teacher ID from token
                Integer teacherId = getUserIdFromToken(token);

                if (teacherId == null) {
                    return ResponseEntity.status(401).body(ResultVO.fail("未授权访问", errors));
                }

                List<CourseDTO> courses = courseService.getCoursesByTeacher(teacherId);
                return ResponseEntity.ok(ResultVO.success(courses));
            }


            @GetMapping("/by-semester")
            public ResponseEntity<ResultVO<List<CourseDTO>>> getCoursesBySemester(@RequestParam String semester) {
                List<CourseDTO> courses = courseService.getCoursesBySemester(semester);
                return ResponseEntity.ok(ResultVO.success(courses));
            }

            @GetMapping("/search")
            public ResponseEntity<ResultVO<List<CourseDTO>>> searchCourses(@RequestParam String keyword) {
                List<CourseDTO> courses = courseService.searchCourses(keyword);
                return ResponseEntity.ok(ResultVO.success(courses));
            }

            @GetMapping("/count")
            public ResponseEntity<ResultVO<Integer>> getCourseCount() {
                List<CourseDTO> courses = courseService.getAllCourses();
                return ResponseEntity.ok(ResultVO.success(courses.size()));
            }

    @PostMapping("/add-by-teacher")
    public ResponseEntity<ResultVO<CourseDTO>> addCourseByTeacher(
            @RequestBody @Validated CourseDTO courseDTO,
            @RequestHeader("Authorization") String token) {

        // Extract teacher ID from token
        Integer teacherId = getUserIdFromToken(token);
        if (teacherId == null) {
            return ResponseEntity.status(401).body(ResultVO.fail("未授权访问", errors));
        }

        // Set the teacher ID from the token
        courseDTO.setTeacherId(teacherId);

        // Generate a unique course code if not provided
        if (courseDTO.getCourseCode() == null || courseDTO.getCourseCode().isEmpty()) {
            courseDTO.setCourseCode("C" + System.currentTimeMillis());
        }
        // Check if course code already exists
        else if (courseService.isCourseCodeExists(courseDTO.getCourseCode())) {
            return ResponseEntity.ok(ResultVO.fail("课程编号已存在", errors));
        }
        CourseDTO createdCourse = courseService.createCourse(courseDTO);
        return ResponseEntity.ok(ResultVO.success(createdCourse));
    }

            @PostMapping("/update")
            public ResponseEntity<ResultVO<CourseDTO>> updateCourse(@RequestBody @Validated CourseDTO courseDTO) {
                // 检查要更新的课程是否与其他课程的编号冲突
                Optional<CourseDTO> existingCourse = courseService.getCourseByCourseCode(courseDTO.getCourseCode());
                if (existingCourse.isPresent() && !existingCourse.get().getId().equals(courseDTO.getId())) {
                    return ResponseEntity.ok(ResultVO.fail("课程编号已被其他课程使用", errors));
                }

                Optional<CourseDTO> updatedCourse = courseService.updateCourse(courseDTO.getId(), courseDTO);
                if (updatedCourse.isPresent()) {
                    return ResponseEntity.ok(ResultVO.success(updatedCourse.get()));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }

            @PostMapping("/delete")
            public ResponseEntity<ResultVO<Integer>> deleteCourse(@RequestParam String token,
                                                                 @RequestParam Integer id) {
                // Extract user/teacher ID from token
                Integer uid = getUserIdFromToken(token);
                if (uid == null) {
                    return ResponseEntity.status(401).body(ResultVO.fail("未授权访问", errors));
                }
                boolean deleted = courseService.deleteCourse(id);
                if (deleted) {
                    return ResponseEntity.ok(ResultVO.success(id));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }

            @PostMapping("/deactivate")
            public ResponseEntity<ResultVO<CourseDTO>> deactivateCourse(@RequestParam Integer id) {
                Optional<CourseDTO> deactivatedCourse = courseService.deactivateCourse(id);
                if (deactivatedCourse.isPresent()) {
                    return ResponseEntity.ok(ResultVO.success(deactivatedCourse.get()));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }

            @PostMapping("/activate")
            public ResponseEntity<ResultVO<CourseDTO>> activateCourse(@RequestParam Integer id) {
                Optional<CourseDTO> activatedCourse = courseService.activateCourse(id);
                if (activatedCourse.isPresent()) {
                    return ResponseEntity.ok(ResultVO.success(activatedCourse.get()));
                } else {
                    return ResponseEntity.ok(ResultVO.fail("课程不存在", errors));
                }
            }
        }