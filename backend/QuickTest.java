import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class QuickTest {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = "$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKKE6M7qhNST1VL7xQWQ.jdrJl3K";
        boolean matches = encoder.matches("123456", hash);
        System.out.println("Password matches: " + matches);
        
        // 也测试一下生成新的哈希
        String newHash = encoder.encode("123456");
        System.out.println("New hash: " + newHash);
        System.out.println("New hash matches: " + encoder.matches("123456", newHash));
    }
}