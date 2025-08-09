package com.bonplan.tunisie.repository;

import com.bonplan.tunisie.entity.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    /**
     * Find properties by status
     */
    Page<Property> findByStatus(Property.PropertyStatus status, Pageable pageable);

    /**
     * Find featured properties
     */
    Page<Property> findByFeaturedTrue(Pageable pageable);

    /**
     * Find properties by type
     */
    Page<Property> findByType(Property.PropertyType type, Pageable pageable);

    /**
     * Find properties by location (case insensitive)
     */
    Page<Property> findByLocationContainingIgnoreCase(String location, Pageable pageable);

    /**
     * Find properties by max guests capacity
     */
    Page<Property> findByMaxGuestsGreaterThanEqual(Integer maxGuests, Pageable pageable);

    /**
     * Find properties within price range
     */
    @Query("SELECT p FROM Property p WHERE p.pricePerNight BETWEEN :minPrice AND :maxPrice")
    Page<Property> findByPriceRange(@Param("minPrice") BigDecimal minPrice, 
                                   @Param("maxPrice") BigDecimal maxPrice, 
                                   Pageable pageable);

    /**
     * Search properties by name or description (case insensitive)
     */
    @Query("SELECT p FROM Property p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Property> searchByNameOrDescription(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find available properties for specific dates
     */
    @Query("SELECT p FROM Property p WHERE p.status = 'AVAILABLE' AND p.id NOT IN " +
           "(SELECT b.property.id FROM Booking b WHERE " +
           "((b.checkInDate <= :checkOut AND b.checkOutDate >= :checkIn) AND " +
           "b.status IN ('CONFIRMED', 'PENDING')))")
    Page<Property> findAvailableProperties(@Param("checkIn") LocalDate checkIn, 
                                          @Param("checkOut") LocalDate checkOut, 
                                          Pageable pageable);

    /**
     * Find properties with amenity
     */
    @Query("SELECT p FROM Property p WHERE :amenity MEMBER OF p.amenities")
    Page<Property> findByAmenity(@Param("amenity") String amenity, Pageable pageable);

    /**
     * Find properties near location (within radius)
     */
    @Query("SELECT p FROM Property p WHERE " +
           "(:latitude IS NULL OR :longitude IS NULL OR " +
           "(6371 * acos(cos(radians(:latitude)) * cos(radians(p.latitude)) * " +
           "cos(radians(p.longitude) - radians(:longitude)) + " +
           "sin(radians(:latitude)) * sin(radians(p.latitude)))) <= :radiusKm)")
    Page<Property> findNearLocation(@Param("latitude") Double latitude, 
                                   @Param("longitude") Double longitude, 
                                   @Param("radiusKm") Double radiusKm, 
                                   Pageable pageable);

    /**
     * Find properties ordered by average rating
     */
    @Query("SELECT p FROM Property p LEFT JOIN p.reviews r " +
           "GROUP BY p.id ORDER BY AVG(r.rating) DESC")
    Page<Property> findOrderByAverageRating(Pageable pageable);

    /**
     * Find properties with minimum rating
     */
    @Query("SELECT p FROM Property p LEFT JOIN p.reviews r " +
           "GROUP BY p.id HAVING AVG(r.rating) >= :minRating OR COUNT(r) = 0")
    Page<Property> findWithMinimumRating(@Param("minRating") Double minRating, Pageable pageable);

    /**
     * Find most booked properties
     */
    @Query("SELECT p FROM Property p LEFT JOIN p.bookings b " +
           "GROUP BY p.id ORDER BY COUNT(b) DESC")
    Page<Property> findMostBooked(Pageable pageable);

    /**
     * Complex search with multiple filters
     */
    @Query("SELECT DISTINCT p FROM Property p WHERE " +
           "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
           "(:minPrice IS NULL OR p.pricePerNight >= :minPrice) AND " +
           "(:maxPrice IS NULL OR p.pricePerNight <= :maxPrice) AND " +
           "(:maxGuests IS NULL OR p.maxGuests >= :maxGuests) AND " +
           "(:type IS NULL OR p.type = :type) AND " +
           "p.status = 'AVAILABLE'")
    Page<Property> searchProperties(@Param("location") String location,
                                   @Param("minPrice") BigDecimal minPrice,
                                   @Param("maxPrice") BigDecimal maxPrice,
                                   @Param("maxGuests") Integer maxGuests,
                                   @Param("type") Property.PropertyType type,
                                   Pageable pageable);

    /**
     * Find properties with specific amenities
     */
    @Query("SELECT p FROM Property p WHERE " +
           "(:amenities IS NULL OR " +
           "SIZE(:amenities) = (SELECT COUNT(a) FROM Property p2 JOIN p2.amenities a " +
           "WHERE p2.id = p.id AND a IN :amenities))")
    Page<Property> findByAmenities(@Param("amenities") List<String> amenities, Pageable pageable);

    /**
     * Count properties by type
     */
    long countByType(Property.PropertyType type);

    /**
     * Count available properties
     */
    long countByStatus(Property.PropertyStatus status);

    /**
     * Find recent properties (added in last N days)
     */
    @Query("SELECT p FROM Property p WHERE p.createdAt >= :since")
    Page<Property> findRecentProperties(@Param("since") LocalDate since, Pageable pageable);
}