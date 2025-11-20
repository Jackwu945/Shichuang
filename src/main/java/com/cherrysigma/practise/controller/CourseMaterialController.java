package com.cherrysigma.practise.controller;

        import com.cherrysigma.practise.dto.CourseMaterialDto;
        import com.cherrysigma.practise.exception.BusinessException;
        import com.cherrysigma.practise.service.CourseMaterialService;
        import com.cherrysigma.practise.service.CourseService;
        import com.cherrysigma.practise.util.JwtUtil;
        import com.cherrysigma.practise.vo.ResultVO;
        import org.springframework.beans.factory.annotation.Autowired;
        import org.springframework.core.io.Resource;
        import org.springframework.http.HttpHeaders;
        import org.springframework.http.MediaType;
        import org.springframework.http.ResponseEntity;
        import org.springframework.web.bind.annotation.*;

        import jakarta.servlet.http.HttpServletRequest;
        import java.io.IOException;
        import java.util.List;

        @RestController
        @RequestMapping("/api/course-materials")
        public class CourseMaterialController {

            @Autowired
            private CourseMaterialService courseMaterialService;

            @Autowired
            private CourseService courseService;

            @GetMapping("/list/{courseId}")
            public ResultVO<List<CourseMaterialDto>> getCourseMaterials(@PathVariable Long courseId) {
                List<CourseMaterialDto> materials = courseMaterialService.findVisibleByCourseId(courseId);
                return ResultVO.success(materials);
            }

            @GetMapping("/admin/list/{courseId}")
            public ResultVO<List<CourseMaterialDto>> getAllCourseMaterials(
                    @PathVariable Long courseId,
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                Integer userId = JwtUtil.getUserIdFromToken(token);
                String role = JwtUtil.getRoleFromToken(token);

                // Check role - assuming admin or teacher roles have permission
                if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限管理此课程资料");
                }

                List<CourseMaterialDto> materials = courseMaterialService.findAllByCourseId(courseId);
                return ResultVO.success(materials);
            }
            @GetMapping("/teacher/materials")
            public ResultVO<List<CourseMaterialDto>> getTeacherMaterials(
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                Integer userId = JwtUtil.getUserIdFromToken(token);
                String role = JwtUtil.getRoleFromToken(token);

                // Check if user is a teacher
                if (!"teacher".equalsIgnoreCase(role) && !"admin".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限查看教师资料");
                }

                // Get all materials uploaded by this teacher
                List<CourseMaterialDto> materials = courseMaterialService.findAllByUploaderId(userId);
                return ResultVO.success(materials);
            }
            @GetMapping("/download/{id}")
            public ResponseEntity<Resource> downloadFile(@PathVariable Long id, HttpServletRequest request) throws IOException {
                // Get the material
                CourseMaterialDto material = courseMaterialService.findById(id);

                // Load file as Resource
                Resource resource = courseMaterialService.loadFileAsResource(material.getFilePath());

                // Try to determine file's content type
                String contentType = request.getServletContext().getMimeType(resource.getFile().getAbsolutePath());
                if (contentType == null) {
                    contentType = "application/octet-stream";
                }

                // Increment download count
                courseMaterialService.incrementDownloadCount(id);

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + material.getFileName() + "\"")
                        .body(resource);
            }

            @PutMapping("/{id}")
            public ResultVO<CourseMaterialDto> updateMaterial(
                    @PathVariable Long id,
                    @RequestParam("title") String title,
                    @RequestParam(value = "description", required = false) String description,
                    @RequestParam("isVisible") Boolean isVisible,
                    @RequestParam(value = "sortOrder", required = false, defaultValue = "0") Integer sortOrder,
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                String role = JwtUtil.getRoleFromToken(token);

                // Check role permissions
                if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限修改此课程资料");
                }

                CourseMaterialDto updated = courseMaterialService.update(id, title, description, isVisible, sortOrder);
                return ResultVO.success(updated);
            }

            @PutMapping("/{id}/filename")
            public ResultVO<CourseMaterialDto> updateFileName(
                    @PathVariable Long id,
                    @RequestParam("fileName") String fileName,
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                String role = JwtUtil.getRoleFromToken(token);

                // Check role permissions
                if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限修改此课程资料");
                }

                CourseMaterialDto updated = courseMaterialService.updateFileName(id, fileName);
                return ResultVO.success(updated);
            }
            @PostMapping("/upload")
            public ResultVO<CourseMaterialDto> uploadMaterial(
                    @RequestParam("courseId") Long courseId,
                    @RequestParam("title") String title,
                    @RequestParam(value = "description", required = false) String description,
                    @RequestParam("filePath") String filePath,
                    @RequestParam("fileName") String fileName,
                    @RequestParam("fileType") String fileType,
                    @RequestParam("fileSize") Long fileSize,
                    @RequestParam("isVisible") Boolean isVisible,
                    @RequestParam(value = "sortOrder", required = false, defaultValue = "0") Integer sortOrder,
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                Integer userId = JwtUtil.getUserIdFromToken(token);
                String role = JwtUtil.getRoleFromToken(token);

                // Check role permissions
                if (!"admin".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限上传课程资料");
                }

                CourseMaterialDto created = courseMaterialService.create(
                        courseId, userId, title, description, filePath,
                        fileName, fileType, fileSize, isVisible, sortOrder
                );

                return ResultVO.success(created);
            }
            @DeleteMapping("/{id}")
            public ResultVO<Void> deleteMaterial(
                    @PathVariable Long id,
                    @RequestHeader("Authorization") String tokenHeader) {

                String token = extractToken(tokenHeader);
                String role = JwtUtil.getRoleFromToken(token);

                // Check role permissions
                if (!"admin".equalsIgnoreCase(role) && !"teacher".equalsIgnoreCase(role)) {
                    throw new BusinessException("您没有权限删除此课程资料");
                }

                courseMaterialService.delete(id);
                return ResultVO.success(null);
            }

            /**
             * Helper method to extract token from Authorization header
             */
            private String extractToken(String tokenHeader) {
                if (tokenHeader == null) {
                    throw new BusinessException("未授权的访问：缺少授权头");
                }

                // If token starts with "Bearer ", remove the prefix
                if (tokenHeader.startsWith("Bearer ")) {
                    return tokenHeader.substring(7);
                }

                // Return the token as-is if it doesn't have the Bearer prefix
                return tokenHeader;
            }
        }