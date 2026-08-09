package com.demo.Repository;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.Model.User;



@Repository
public interface UserRepository extends JpaRepository<User, Long>{
	
	@Query("Select u from User u where LOWER(u.fullName) like LOWER(CONCAT('%',:name,'%'))")
	List<User> getUserByName(@Param("name") String name);
	

	
	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email")
	boolean isExistsByEmail(@Param("email") String email);
	
    
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.email = :email")
    boolean existsByEmail(@Param("email") String email);
  
    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%',:name,'%'))")
    Page<User> findUsersByNameContaining(@Param("name") String name, Pageable pageable);
    

    @Query("SELECT u FROM User u WHERE u.isActive = true")
    Page<User> findActiveUsers(Pageable pageable);
	
}
 