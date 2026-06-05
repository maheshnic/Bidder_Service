package com.nic.bidder.service.Repository.Appliction;
import com.nic.bidder.service.Entity.Application.PwdBackgroundDeclaration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;




public interface PwdBackgroundDeclarationRepository extends JpaRepository<PwdBackgroundDeclaration, Long> {
    Optional<PwdBackgroundDeclaration>
    findByApplicationId_Id(Long applicationId);
}
