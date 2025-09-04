package com.example.BankingApplication.Repositories;

import com.example.BankingApplication.Entities.Uploads.UploadFile;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UploadsRepo extends JpaRepository<UploadFile,Long> {
    @Lock(LockModeType.READ)
    @Query("SELECT u FROM UploadFile u WHERE u.usersDetails.username = :username")
    List<UploadFile> findAllUploadsByUserName(@Param("username") String username);

    @Query("SELECT u FROM UploadFile u WHERE u.id = :id AND u.usersDetails.username = :username")
    UploadFile findByEntryAndUserName(@Param("username") String username, @Param("id") Long entry);
}
