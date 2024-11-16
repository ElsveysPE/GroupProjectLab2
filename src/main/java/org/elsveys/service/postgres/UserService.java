package org.elsveys.service.postgres;

import jakarta.persistence.EntityManager;
import org.elsveys.dto.view.ActiveUserDTO;
import org.elsveys.dto.view.UserWorkloadDTO;
import org.elsveys.entity.User;
import org.elsveys.repository.jpa.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private final EntityManager entityManager;

    public UserService(UserRepository userRepository, EntityManager entityManager){
        this.userRepository = userRepository;
        this.entityManager = entityManager;
    }

    public User getUser(Integer id){
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
    }

    public User createUser(User user){
        return userRepository.save(user);
    }

    public User updateUser(User user){
        return userRepository.save(user);
    }

    public void softDeleteUser(Integer id){
        entityManager.createNativeQuery("CALL soft_delete_user(:id)")
                .setParameter("id", id)
                .executeUpdate();
    }

    public void restoreUser(Integer id){
        entityManager.createNativeQuery("CALL restore_user(:id)")
                .setParameter("id", id)
                .executeUpdate();
    }

    public Integer countTasks(Integer id){
        return (Integer) entityManager.createNativeQuery("SELECT count_tasks(:id)")
                .setParameter("id", id)
                .getSingleResult();
    }

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public User getUserByAlias(String alias) {
        return userRepository.findByCredentialsAlias(alias)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
    public List<UserWorkloadDTO> getUserWorkload(){
        List<Object[]> rows = entityManager
                .createNativeQuery("SELECT username, specialization, task_name FROM user_workload;")
                .getResultList();
        return rows.stream()
                .map(row -> new UserWorkloadDTO(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2]
                ))
                .collect(Collectors.toList());
    }

    public List<ActiveUserDTO> getActiveUsers(){
        List<Object[]> rows = entityManager
                .createNativeQuery("SELECT SELECT username, email, role, specialization FROM active_users;")
                .getResultList();
        return rows.stream()
                .map(row -> new ActiveUserDTO(
                        (String) row[0],
                        (String) row[1],
                        (String) row[2],
                        (String) row[3]
                ))
                .collect(Collectors.toList());
    }
}
