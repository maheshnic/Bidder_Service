package com.nic.bidder.service.Repository.Application;

import com.nic.bidder.service.Entity.Application.ApplicationCoreDetails;
import com.nic.bidder.service.Entity.Users;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationCoreDetailsRepository extends JpaRepository<ApplicationCoreDetails, Long> {

    @Query("""
            select a from ApplicationCoreDetails a
            where a.userId = :user
              and a.userUuid = :userUuid
              and a.id = :applicationId
              and (:applicationUuid is null or a.applicationUuid = :applicationUuid)
            """)
    Optional<ApplicationCoreDetails> findByUserAndUuidAndApplicationUuid(@Param("user") Users user,
                                                                         @Param("userUuid") String userUuid,
                                                                         @Param("applicationId") Long applicationId,
                                                                         @Param("applicationUuid") String applicationUuid);

    Optional<ApplicationCoreDetails> findByUserIdAndUserUuidAndIdAndApplicationUuid(Users user, String userUuid, Long applicationId , String applicationUuid);

    @Query("""
            select a from ApplicationCoreDetails a
            where a.userId = :user
              and a.userUuid = :userUuid
              and upper(coalesce(a.finalStatus, '')) = upper(:finalStatus)
            order by a.id desc
            """)
    List<ApplicationCoreDetails> findLatestByUserAndFinalStatus(@Param("user") Users user,
                                                                @Param("userUuid") String userUuid,
                                                                @Param("finalStatus") String finalStatus,
                                                                Pageable pageable);

    boolean existsByPanNumberIgnoreCase(String panNumber);
    boolean existsByMobileNumber(String mobileNumber);

@Query("""
        select a from ApplicationCoreDetails a
        where a.userId = :user
          and a.userUuid = :userUuid
        order by a.id desc
        """)
List<ApplicationCoreDetails> findByUserAndUserUuid(@Param("user") Users user,
                                                   @Param("userUuid") String userUuid);

}
