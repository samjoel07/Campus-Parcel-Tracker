package edu.iare.parceltracker.service;

import edu.iare.parceltracker.model.StaffUser;
import edu.iare.parceltracker.repository.StaffUserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaffUserDetailsService implements UserDetailsService {

    private final StaffUserRepository staffUserRepository;

    public StaffUserDetailsService(StaffUserRepository staffUserRepository) {
        this.staffUserRepository = staffUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        StaffUser staff = staffUserRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Staff user not found: " + username));

        return new User(
                staff.getUsername(),
                staff.getPasswordHash(),
                List.of(new SimpleGrantedAuthority(staff.getRole()))
        );
    }
}
