package org.example.share_persistence.AuthDetails;


import lombok.RequiredArgsConstructor;
import org.example.share_persistence.Entity.User;
import org.example.share_persistence.Entity.UserAuthentication;
import org.example.share_persistence.Repository.UserAuthenticationRepository;
import org.example.share_persistence.Repository.UserRepository;
import org.example.share_persistence.RequestBean.LoginRequest;
import org.example.share_persistence.RequestBean.RegisterRequest;
import org.example.share_persistence.ResponseBean.AuthResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserAuthenticationRepository userAuthenticationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserRepository userRepository;


    public String register(RegisterRequest request) {
        // ✅ Only check username uniqueness
        if (userAuthenticationRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken!");
        }


         userAuthenticationRepository.findByEmail(request.getEmail()).ifPresent(u -> {
             throw new RuntimeException("Email already registered!");
         });

        // 1 Create profile (User)
      User profile = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .bio(request.getBio())
                .location(request.getLocation())
                .profileHeadline(request.getProfileHeadline())
                .build();

        // 2) Create credentials (UserAuthentication)
        UserAuthentication auth = UserAuthentication.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(request.getRoles())
                .user(profile)
                .build();

        //  Link reverse side
        profile.setAuthentication(auth);
        auth.setUser(profile);

        //  Save only the profile
        userRepository.save(profile);

        return "User registered successfully!";
    }

    // Login user and return JWT token
    public AuthResponse login(LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            UserDetails user = (UserDetails) authentication.getPrincipal();
            String token = jwtService.generateToken(user);

            return new AuthResponse(token);

        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password!");
        }
    }
}
