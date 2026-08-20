package com.vaxslot.user;

import com.vaxslot.audit.Auditable;
import com.vaxslot.exception.ResourceNotFoundException;
import com.vaxslot.user.dto.DependentRequest;
import com.vaxslot.user.dto.DependentResponse;
import com.vaxslot.user.dto.UserProfileResponse;
import com.vaxslot.user.dto.UserUpdateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final DependentRepository dependentRepository;

    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return UserProfileResponse.from(user);
    }

    @Transactional
    @Auditable(action = "UPDATE_PROFILE", entity = "User")
    public UserProfileResponse updateUserProfile(Long userId, UserUpdateRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }
        if (request.getPhone() != null) {
            user.setPhone(request.getPhone());
        }
        if (request.getMedicalHistory() != null) {
            user.setMedicalHistory(request.getMedicalHistory());
        }
        user.setUpdatedAt(LocalDateTime.now());

        user = userRepository.save(user);
        return UserProfileResponse.from(user);
    }

    @Transactional
    @Auditable(action = "SOFT_DELETE", entity = "User")
    public void softDeleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setStatus(UserStatus.DELETED);
        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public List<DependentResponse> getDependents(Long userId) {
        return dependentRepository.findByUserId(userId).stream()
                .map(DependentResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional
    @Auditable(action = "ADD_DEPENDENT", entity = "Dependent")
    public DependentResponse addDependent(Long userId, DependentRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Dependent dependent = Dependent.builder()
                .user(user)
                .fullName(request.getFullName())
                .relationship(request.getRelationship())
                .dob(request.getDob())
                .gender(request.getGender())
                .documentType(request.getDocumentType())
                .documentNumber(request.getDocumentNumber())
                .medicalHistory(request.getMedicalHistory())
                .build();

        dependent = dependentRepository.save(dependent);
        return DependentResponse.from(dependent);
    }

    @Transactional
    @Auditable(action = "UPDATE_DEPENDENT", entity = "Dependent")
    public DependentResponse updateDependent(Long userId, Long dependentId, DependentRequest request) {
        Dependent dependent = dependentRepository.findByIdAndUserId(dependentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Dependent not found with id: " + dependentId));

        dependent.setFullName(request.getFullName());
        dependent.setRelationship(request.getRelationship());
        dependent.setDob(request.getDob());
        dependent.setGender(request.getGender());
        dependent.setDocumentType(request.getDocumentType());
        dependent.setDocumentNumber(request.getDocumentNumber());
        dependent.setMedicalHistory(request.getMedicalHistory());
        dependent.setUpdatedAt(LocalDateTime.now());

        dependent = dependentRepository.save(dependent);
        return DependentResponse.from(dependent);
    }

    @Transactional
    @Auditable(action = "DELETE_DEPENDENT", entity = "Dependent")
    public void deleteDependent(Long userId, Long dependentId) {
        Dependent dependent = dependentRepository.findByIdAndUserId(dependentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Dependent not found with id: " + dependentId));
        dependentRepository.delete(dependent);
    }

    @Transactional
    public String updatePhotoUrl(Long userId, String photoUrl) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        user.setPhotoUrl(photoUrl);
        userRepository.save(user);
        return photoUrl;
    }
}
