package src.main.java.com.cherrysigma.practise.config;

import src.main.java.com.cherrysigma.practise.service.StorageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.ApplicationContext;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Order(1)
public class StorageStartupLogger implements ApplicationRunner {

    @Autowired(required = false)
    private StorageService storageService;

    @Autowired
    private ApplicationContext applicationContext;

    @Value("${storage.type:local}")
    private String storageType;

    @Override
    public void run(ApplicationArguments args) {
        System.out.println("[StorageStartupLogger] storage.type=" + storageType);
        if (storageService != null) {
            System.out.println("[StorageStartupLogger] Injected StorageService implementation: " + storageService.getClass().getName());
        } else {
            System.out.println("[StorageStartupLogger] StorageService bean is NOT present");
        }

        Map<String, StorageService> beans = applicationContext.getBeansOfType(StorageService.class);
        if (beans.isEmpty()) {
            System.out.println("[StorageStartupLogger] No StorageService beans found in context");
        } else {
            System.out.println("[StorageStartupLogger] All StorageService beans in context:");
            beans.forEach((name, bean) -> System.out.println("  bean name='" + name + "' -> type=" + bean.getClass().getName()));
        }

        // Helpful hint
        if ("r2".equalsIgnoreCase(storageType) && beans.values().stream().noneMatch(b -> b.getClass().getSimpleName().toLowerCase().contains("r2"))) {
            System.out.println("[StorageStartupLogger] WARNING: storage.type=r2 but no R2StorageService bean seems registered.");
            System.out.println("[StorageStartupLogger] Check that the 'r2' profile or property is active and that AWS SDK dependencies are resolvable.");
        }
    }
}
