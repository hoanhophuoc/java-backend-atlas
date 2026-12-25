package bible.security;

import java.util.Map;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public final class PasswordService {

    public static final int CURRENT_BCRYPT_COST = 11;

    private PasswordService() {
    }

    public static PasswordEncoder newEncoder() {
        return new DelegatingPasswordEncoder("bcrypt",
                Map.of("bcrypt", new BCryptPasswordEncoder(CURRENT_BCRYPT_COST)));
    }

    public static PasswordEncoder bcryptAtCost(int cost) {
        return new BCryptPasswordEncoder(cost);
    }

    public static String encodeLowerCost(String rawPassword) {
        return "{bcrypt}" + bcryptAtCost(10).encode(rawPassword);
    }

    public static boolean needsUpgrade(PasswordEncoder encoder, String encodedPassword, String rawPassword) {
        return encoder.matches(rawPassword, encodedPassword) && encoder.upgradeEncoding(encodedPassword);
    }
}
