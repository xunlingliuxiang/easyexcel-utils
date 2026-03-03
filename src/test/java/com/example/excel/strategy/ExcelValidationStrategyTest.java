package com.example.excel.strategy;

import com.example.excel.model.ValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * ExcelValidationStrategy 测试类
 */
class ExcelValidationStrategyTest {

    /**
     * 测试用的用户数据类
     */
    static class TestUser {
        private String name;
        private Integer age;
        private String email;

        public TestUser(String name, Integer age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }

        public String getName() {
            return name;
        }

        public Integer getAge() {
            return age;
        }

        public String getEmail() {
            return email;
        }
    }

    private ExcelValidationStrategy<TestUser> ageValidationStrategy;
    private ExcelValidationStrategy<TestUser> emailValidationStrategy;
    private ExcelValidationStrategy<TestUser> disabledStrategy;

    @BeforeEach
    void setUp() {
        // 年龄校验策略：年龄必须在 0-120 之间
        ageValidationStrategy = (data, rowIndex) -> {
            if (data.getAge() == null) {
                return ValidationResult.failure("年龄不能为空");
            }
            if (data.getAge() < 0) {
                return ValidationResult.failure("年龄不能小于0");
            }
            if (data.getAge() > 120) {
                return ValidationResult.failure("年龄不能大于120");
            }
            return ValidationResult.success();
        };

        // 邮箱校验策略：邮箱必须包含 @ 符号
        emailValidationStrategy = new ExcelValidationStrategy<TestUser>() {
            @Override
            public ValidationResult validate(TestUser data, int rowIndex) {
                if (data.getEmail() == null || data.getEmail().isEmpty()) {
                    return ValidationResult.failure("邮箱不能为空");
                }
                if (!data.getEmail().contains("@")) {
                    return ValidationResult.failure("邮箱格式不正确");
                }
                return ValidationResult.success();
            }

            @Override
            public ValidationResult validateField(Object value, String fieldName, int rowIndex) {
                if ("email".equals(fieldName) && value != null) {
                    String email = value.toString();
                    if (!email.contains("@")) {
                        return ValidationResult.failure("邮箱格式不正确");
                    }
                }
                return ValidationResult.success();
            }
        };

        // 禁用的校验策略
        disabledStrategy = new ExcelValidationStrategy<TestUser>() {
            @Override
            public ValidationResult validate(TestUser data, int rowIndex) {
                return ValidationResult.failure("此策略已禁用，不应被调用");
            }

            @Override
            public boolean isEnabled() {
                return false;
            }
        };
    }

    @Test
    void testAgeValidationStrategy_Success() {
        TestUser validUser = new TestUser("张三", 25, "zhangsan@example.com");
        ValidationResult result = ageValidationStrategy.validate(validUser, 0);
        
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testAgeValidationStrategy_NullAge() {
        TestUser nullAgeUser = new TestUser("李四", null, "lisi@example.com");
        ValidationResult result = ageValidationStrategy.validate(nullAgeUser, 1);
        
        assertFalse(result.isValid());
        assertEquals("年龄不能为空", result.getErrorMessage());
    }

    @Test
    void testAgeValidationStrategy_NegativeAge() {
        TestUser negativeAgeUser = new TestUser("王五", -5, "wangwu@example.com");
        ValidationResult result = ageValidationStrategy.validate(negativeAgeUser, 2);
        
        assertFalse(result.isValid());
        assertEquals("年龄不能小于0", result.getErrorMessage());
    }

    @Test
    void testAgeValidationStrategy_AgeTooLarge() {
        TestUser largeAgeUser = new TestUser("赵六", 150, "zhaoliu@example.com");
        ValidationResult result = ageValidationStrategy.validate(largeAgeUser, 3);
        
        assertFalse(result.isValid());
        assertEquals("年龄不能大于120", result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_Success() {
        TestUser validUser = new TestUser("张三", 25, "zhangsan@example.com");
        ValidationResult result = emailValidationStrategy.validate(validUser, 0);
        
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_NullEmail() {
        TestUser nullEmailUser = new TestUser("李四", 30, null);
        ValidationResult result = emailValidationStrategy.validate(nullEmailUser, 1);
        
        assertFalse(result.isValid());
        assertEquals("邮箱不能为空", result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_EmptyEmail() {
        TestUser emptyEmailUser = new TestUser("王五", 35, "");
        ValidationResult result = emailValidationStrategy.validate(emptyEmailUser, 2);
        
        assertFalse(result.isValid());
        assertEquals("邮箱不能为空", result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_InvalidFormat() {
        TestUser invalidEmailUser = new TestUser("赵六", 40, "invalid-email");
        ValidationResult result = emailValidationStrategy.validate(invalidEmailUser, 3);
        
        assertFalse(result.isValid());
        assertEquals("邮箱格式不正确", result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_ValidateField_Success() {
        ValidationResult result = emailValidationStrategy.validateField("valid@example.com", "email", 0);
        
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_ValidateField_InvalidFormat() {
        ValidationResult result = emailValidationStrategy.validateField("invalid-email", "email", 0);
        
        assertFalse(result.isValid());
        assertEquals("邮箱格式不正确", result.getErrorMessage());
    }

    @Test
    void testEmailValidationStrategy_ValidateField_OtherField() {
        ValidationResult result = emailValidationStrategy.validateField("张三", "name", 0);
        
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }

    @Test
    void testDisabledStrategy_IsDisabled() {
        assertFalse(disabledStrategy.isEnabled());
    }

    @Test
    void testDefaultIsEnabled() {
        ExcelValidationStrategy<TestUser> defaultStrategy = (data, rowIndex) -> ValidationResult.success();
        assertTrue(defaultStrategy.isEnabled());
    }

    @Test
    void testDefaultValidateField() {
        ExcelValidationStrategy<TestUser> defaultStrategy = (data, rowIndex) -> ValidationResult.success();
        
        // 默认的 validateField 应该总是返回成功
        ValidationResult result = defaultStrategy.validateField("any value", "any field", 0);
        assertTrue(result.isValid());
        assertNull(result.getErrorMessage());
    }
}