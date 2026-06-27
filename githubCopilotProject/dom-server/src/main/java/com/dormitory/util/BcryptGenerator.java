package com.dormitory.util;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * BCryptハッシュ生成（初期データ投入用）
 */
public class BcryptGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String[] passwords = {"admin123", "dorm1234", "hr123456", "finance12"};
        String[] users = {"admin", "dorm_mgr", "hr_mgr", "finance"};
        for (int i = 0; i < passwords.length; i++) {
            System.out.println(users[i] + " / " + passwords[i] + " → " + encoder.encode(passwords[i]));
        }
    }
}
