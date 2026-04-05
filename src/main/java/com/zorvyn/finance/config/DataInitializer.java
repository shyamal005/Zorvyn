package com.zorvyn.finance.config;

import com.zorvyn.finance.domain.FinancialRecord;
import com.zorvyn.finance.domain.Role;
import com.zorvyn.finance.domain.TransactionType;
import com.zorvyn.finance.domain.UserAccount;
import com.zorvyn.finance.repository.FinancialRecordRepository;
import com.zorvyn.finance.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final UserAccountRepository userAccountRepository;
    private final FinancialRecordRepository financialRecordRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedDemoData() {
        return args -> {
            if (userAccountRepository.count() > 0) {
                return;
            }

            var admin = userAccountRepository.save(UserAccount.builder()
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .email("admin@example.com")
                    .role(Role.ADMIN)
                    .active(true)
                    .build());
            userAccountRepository.save(UserAccount.builder()
                    .username("analyst")
                    .passwordHash(passwordEncoder.encode("analyst123"))
                    .email("analyst@example.com")
                    .role(Role.ANALYST)
                    .active(true)
                    .build());
            userAccountRepository.save(UserAccount.builder()
                    .username("viewer")
                    .passwordHash(passwordEncoder.encode("viewer123"))
                    .email("viewer@example.com")
                    .role(Role.VIEWER)
                    .active(true)
                    .build());

            Instant ts = Instant.now();
            // a handful of lines so the dashboard isn't empty on day 1
            financialRecordRepository.save(FinancialRecord.builder()
                    .amount(new BigDecimal("5000.00"))
                    .type(TransactionType.INCOME)
                    .category("Salary")
                    .occurredOn(LocalDate.now().withDayOfMonth(1))
                    .notes("payroll")
                    .createdBy(admin)
                    .createdAt(ts)
                    .build());
            financialRecordRepository.save(FinancialRecord.builder()
                    .amount(new BigDecimal("120.50"))
                    .type(TransactionType.EXPENSE)
                    .category("Utilities")
                    .occurredOn(LocalDate.now().minusDays(3))
                    .notes("power bill")
                    .createdBy(admin)
                    .createdAt(ts)
                    .build());
            financialRecordRepository.save(FinancialRecord.builder()
                    .amount(new BigDecimal("45.00"))
                    .type(TransactionType.EXPENSE)
                    .category("Food")
                    .occurredOn(LocalDate.now().minusDays(1))
                    .notes("groceries")
                    .createdBy(admin)
                    .createdAt(ts)
                    .build());
        };
    }
}
