package src.main.java.com.cherrysigma.practise.controller;

    import org.springframework.stereotype.Controller;
    import org.springframework.web.bind.annotation.GetMapping;
    import org.springframework.web.bind.annotation.RequestMapping;
    import org.springframework.web.bind.annotation.ResponseBody;

    @Controller
    @RequestMapping("/")
    public class hello {
        @GetMapping
        @ResponseBody
        public String helloWorld(){
            return "This is a springboot application with a controller that handles requests to the root path.";
        }

        @GetMapping("/api")
        @ResponseBody
        public String helloApi() {
            return "Api endpoint is working!";
        }
    }