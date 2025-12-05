package src.main.java.com.cherrysigma.practise.dto;

    import jakarta.validation.constraints.NotBlank;

    public class LoginDTO {
        @NotBlank(message = "登录名不能为空")
        private String loginName;

        @NotBlank(message = "密码不能为空")
        private String password;

        private Boolean rememberMe;

        // Getters and setters
        public String getLoginName() {
            return loginName;
        }

        public void setLoginName(String loginName) {
            this.loginName = loginName;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public Boolean getRememberMe() {
            return rememberMe;
        }

        public void setRememberMe(Boolean rememberMe) {
            this.rememberMe = rememberMe;
        }
    }