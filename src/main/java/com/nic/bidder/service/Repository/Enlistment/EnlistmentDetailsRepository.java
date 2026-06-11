package com.nic.bidder.service.Repository.Enlistment;

import com.nic.bidder.service.Entity.Enlistment.EnlistmentDetails;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnlistmentDetailsRepository extends JpaRepository<EnlistmentDetails, Long> {

    boolean existsByPanNumberIgnoreCase(String panNumber);

    @Query("""
            select e from EnlistmentDetails e
            where e.userId = :user
              and e.userUuid = :userUuid
              and e.applicationNo = :applicationNo
              and e.id = :applicationId
              and (e.isSubmitted = false or e.isSubmitted is null)
            """)
    Optional<EnlistmentDetails> findDraftByUserAndApplicationNo(@Param("user") Users user,
                                                                @Param("userUuid") String userUuid,
                                                                @Param("applicationId") Long applicationId,
                                                                @Param("applicationNo") String applicationNo);

    List<EnlistmentDetails> findByUserId_IdAndUserUuid(Long userId, String userUuid);

    @Query("""
                SELECT e
                FROM EnlistmentDetails e
                WHERE e.userId.id = :userId
                  AND e.userUuid = :userUuid
                  AND e.isVerified = 1L
                  AND e.vendorCode = :vendorCode
            """)
    Optional<EnlistmentDetails> findByUserAndStatus(@Param("userId") Long userId, @Param("userUuid") String userUuid,
                                                    @Param("vendorCode") String vendorCode);

    @Query("""
            select e from EnlistmentDetails e
            join fetch e.userId
            where e.isSubmitted = true
              and (e.SendForVerification = false or e.SendForVerification is null)
              and (e.departmentSyncStatus is null or e.departmentSyncStatus in :statuses)
            order by e.updatedAt asc
            """)
    List<EnlistmentDetails> findDepartmentSyncCandidates(@Param("statuses") Collection<String> statuses);

    Optional<EnlistmentDetails> findByApplicationNoAndApplicationUuid(String applicationNo, String applicationUuid);

    Optional<EnlistmentDetails> findByIdAndApplicationUuidAndApplicationNo(Long applicationId, String applicationUuid, String applicationNo);

    Optional<EnlistmentDetails> findByApplicationNo(String applicationNo);

    Optional<EnlistmentDetails> findByApplicationUuid(String applicationUuid);
}
