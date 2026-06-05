package com.nic.bidder.service.Repository.Appliction;
import com.nic.bidder.service.Entity.Application.PartnerDirectorDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;




public interface PartnerDirectorRepository extends JpaRepository<PartnerDirectorDetails, Long> {
    List<PartnerDirectorDetails> findByApplicationId_Id(Long applicationId);
}
