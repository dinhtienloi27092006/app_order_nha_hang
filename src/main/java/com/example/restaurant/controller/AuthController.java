package com.example.restaurant.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.restaurant.dto.AuthRequest;
import com.example.restaurant.dto.AuthResponse;
import com.example.restaurant.entity.Customer;
import com.example.restaurant.repository.CustomerRepository;
import com.example.restaurant.service.EmailService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin
public class AuthController {

    private final CustomerRepository customerRepository;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @PostMapping("/register")
    public AuthResponse register(@RequestBody AuthRequest request) {
        if (request.getUsername() == null || request.getPassword() == null || request.getUsername().isBlank() || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đăng nhập và mật khẩu là bắt buộc");
        }
        if (!request.getUsername().endsWith("@gmail.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đăng nhập bắt buộc phải là tài khoản Gmail (@gmail.com)");
        }
        if (customerRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tên đăng nhập đã tồn tại");
        }
        if (request.getPhone() != null && !request.getPhone().isBlank() && customerRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Số điện thoại đã được liên kết với tài khoản khác");
        }

        Customer customer = new Customer();
        customer.setUsername(request.getUsername());
        customer.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        customer.setFullName(request.getFullName());
        customer.setPhone(request.getPhone());
        customer.setRole("CUSTOMER");
        customer = customerRepository.save(customer);

        return new AuthResponse(customer.getId(), customer.getUsername(), customer.getRole(), "Đăng ký thành công", customer.getPoints(), customer.getTotalSpent(), customer.getPhone());
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody AuthRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank() || !request.getUsername().endsWith("@gmail.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đăng nhập phải là tài khoản Gmail (@gmail.com)");
        }
        Customer customer = customerRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Thông tin đăng nhập không đúng"));

        if (!passwordEncoder.matches(request.getPassword(), customer.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Thông tin đăng nhập không đúng");
        }

        return new AuthResponse(customer.getId(), customer.getUsername(), customer.getRole(), "Đăng nhập thành công", customer.getPoints(), customer.getTotalSpent(), customer.getPhone());
    }

    @PostMapping("/admin/register")
    public AuthResponse registerAdmin(@RequestBody AuthRequest request) {
        if (request.getUsername() == null || request.getPassword() == null || request.getUsername().isBlank() || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên đăng nhập và mật khẩu admin là bắt buộc");
        }
        if (!request.getUsername().endsWith("@gmail.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tài khoản admin bắt buộc phải là Gmail (@gmail.com)");
        }

        if (customerRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản Gmail này đã được sử dụng!");
        }

        Customer admin = new Customer();
        admin.setUsername(request.getUsername());
        admin.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        admin.setFullName("Administrator");
        admin.setRole("ADMIN");
        admin = customerRepository.save(admin);

        return new AuthResponse(admin.getId(), admin.getUsername(), admin.getRole(), "Tạo tài khoản admin thành công", admin.getPoints(), admin.getTotalSpent(), admin.getPhone());
    }

    @PostMapping("/admin/login")
    public AuthResponse adminLogin(@RequestBody AuthRequest request) {
        if (request.getUsername() == null || request.getUsername().isBlank() || !request.getUsername().endsWith("@gmail.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tài khoản admin phải là Gmail (@gmail.com)");
        }
        Customer admin = customerRepository.findByUsername(request.getUsername()).orElse(null);
        if (admin != null && "ADMIN".equals(admin.getRole()) && passwordEncoder.matches(request.getPassword(), admin.getPasswordHash())) {
            return new AuthResponse(admin.getId(), admin.getUsername(), admin.getRole(), "Đăng nhập admin thành công", admin.getPoints(), admin.getTotalSpent(), admin.getPhone());
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Thông tin đăng nhập admin không đúng");
    }

    @GetMapping("/customers/{phone}")
    public Map<String, Object> findCustomerByPhone(@PathVariable String phone) {
        Customer customer = customerRepository.findByPhone(phone)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy khách hàng"));
        return Map.of(
                "id", customer.getId(),
                "fullName", customer.getFullName(),
                "username", customer.getUsername(),
                "phone", customer.getPhone(),
                "points", customer.getPoints(),
                "totalSpent", customer.getTotalSpent());
    }

    @PostMapping("/forgot-password")
    public Map<String, String> forgotPassword(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email == null || email.isBlank() || !email.endsWith("@gmail.com")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Gmail không hợp lệ");
        }

        Customer customer = customerRepository.findByUsername(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản liên kết với Gmail này"));

        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));
        customer.setOtpCode(otp);
        customer.setOtpExpiry(java.time.LocalDateTime.now().plusMinutes(5));
        customerRepository.save(customer);

        emailService.sendOtpEmail(email, otp);

        return Map.of("message", "Mã OTP đã được gửi về Gmail của bạn");
    }

    @PostMapping("/reset-password")
    public Map<String, String> resetPassword(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String otp = payload.get("otp");
        String newPassword = payload.get("newPassword");

        if (email == null || otp == null || newPassword == null || email.isBlank() || otp.isBlank() || newPassword.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thông tin yêu cầu không đầy đủ");
        }

        Customer customer = customerRepository.findByUsername(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản"));

        if (customer.getOtpCode() == null || !customer.getOtpCode().equals(otp)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP không đúng");
        }

        if (customer.getOtpExpiry() == null || customer.getOtpExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Mã OTP đã hết hạn");
        }

        customer.setPasswordHash(passwordEncoder.encode(newPassword));
        customer.setOtpCode(null);
        customer.setOtpExpiry(null);
        customerRepository.save(customer);

        return Map.of("message", "Đổi mật khẩu thành công. Vui lòng đăng nhập lại.");
    }
}
