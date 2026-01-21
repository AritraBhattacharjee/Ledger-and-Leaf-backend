package com.demo.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.demo.Model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long>{
	
	@Query("Select u from User u where u.Name=:name")
	User getUserByName(@Param("name") String name);
	
	@Query("Select u from User u where u.Member_ID=:ID")
	User getUserByID(@Param("ID") Long ID);
	
	@Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM User u WHERE u.Email = :email")
	boolean isExistsByEmail(@Param("email") String email);
	
}
