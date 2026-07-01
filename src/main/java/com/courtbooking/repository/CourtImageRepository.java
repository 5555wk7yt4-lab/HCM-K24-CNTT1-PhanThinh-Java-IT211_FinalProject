package com.courtbooking.repository;

import com.courtbooking.entity.Court;
import com.courtbooking.entity.CourtImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourtImageRepository extends JpaRepository<CourtImage, Long> {

    List<CourtImage> findByCourtOrderBySortOrderAsc(Court court);

    void deleteByCourt(Court court);
}
