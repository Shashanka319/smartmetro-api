package com.smartmetro.repository;

import com.smartmetro.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface UserRepository extends JpaRepository<User,Integer> {
   List<User> findByUserName(String userName);//--->> userName is should be same as mentioned in User Entity
   List<User> findByDateBetween(LocalDate startDate, LocalDate endDate);


   //@Query(value="SELECT u FROM User u WHERE u.userName = ?1" )
   // List<User> findByName(String name);
   @Modifying
   @Transactional
   @Query("DELETE FROM User u WHERE u.userName = ?1")
   void deleteByName(String name);
}
