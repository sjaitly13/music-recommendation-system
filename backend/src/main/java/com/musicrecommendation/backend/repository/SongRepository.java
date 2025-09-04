package com.musicrecommendation.backend.repository;

import com.musicrecommendation.backend.entity.Song;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Song entity.
 * 
 * Provides data access methods for:
 * - Basic CRUD operations
 * - Song search and filtering
 * - Popularity-based queries
 * - Audio feature-based queries for ML
 */
@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    /**
     * Find song by title and artist (case-insensitive)
     */
    Optional<Song> findByTitleIgnoreCaseAndArtistIgnoreCase(String title, String artist);

    /**
     * Find songs by artist (case-insensitive)
     */
    List<Song> findByArtistIgnoreCase(String artist);

    /**
     * Find songs by genre (case-insensitive)
     */
    List<Song> findByGenreIgnoreCase(String genre);

    /**
     * Find songs by release year
     */
    List<Song> findByReleaseYear(Integer releaseYear);

    /**
     * Find songs by release year range
     */
    List<Song> findByReleaseYearBetween(Integer startYear, Integer endYear);

    /**
     * Find active songs
     */
    List<Song> findByIsActiveTrue();

    /**
     * Find songs by Spotify ID
     */
    Optional<Song> findBySpotifyId(String spotifyId);

    /**
     * Find songs by YouTube ID
     */
    Optional<Song> findByYoutubeId(String youtubeId);

    /**
     * Find songs with partial title match
     */
    List<Song> findByTitleContainingIgnoreCase(String title);

    /**
     * Find songs with partial artist match
     */
    List<Song> findByArtistContainingIgnoreCase(String artist);

    /**
     * Find songs with partial album match
     */
    List<Song> findByAlbumContainingIgnoreCase(String album);

    /**
     * Find songs by minimum popularity score
     */
    List<Song> findByPopularityScoreGreaterThanEqual(Integer minScore);

    /**
     * Find songs by play count range
     */
    List<Song> findByPlayCountBetween(Long minPlays, Long maxPlays);

    /**
     * Find most popular songs
     */
    List<Song> findTop10ByOrderByPopularityScoreDesc();

    /**
     * Find most played songs
     */
    List<Song> findTop10ByOrderByPlayCountDesc();

    /**
     * Find songs by duration range (in seconds)
     */
    List<Song> findByDurationSecondsBetween(Integer minDuration, Integer maxDuration);

    /**
     * Find songs by audio features
     */
    @Query("SELECT s FROM Song s WHERE s.danceability BETWEEN :minDance AND :maxDance " +
           "AND s.energy BETWEEN :minEnergy AND :maxEnergy " +
           "AND s.valence BETWEEN :minValence AND :maxValence")
    List<Song> findByAudioFeatures(
        @Param("minDance") Double minDance, @Param("maxDance") Double maxDance,
        @Param("minEnergy") Double minEnergy, @Param("maxEnergy") Double maxEnergy,
        @Param("minValence") Double minValence, @Param("maxValence") Double maxValence
    );

    /**
     * Find songs by tempo range
     */
    List<Song> findByTempoBetween(Double minTempo, Double maxTempo);

    /**
     * Find songs by acousticness range
     */
    List<Song> findByAcousticnessBetween(Double minAcousticness, Double maxAcousticness);

    /**
     * Find songs by instrumentalness range
     */
    List<Song> findByInstrumentalnessBetween(Double minInstrumentalness, Double maxInstrumentalness);

    /**
     * Find songs by liveness range
     */
    List<Song> findByLivenessBetween(Double minLiveness, Double maxLiveness);

    /**
     * Find songs by speechiness range
     */
    List<Song> findBySpeechinessBetween(Double minSpeechiness, Double maxSpeechiness);

    /**
     * Find trending songs (recent high play count)
     */
    @Query("SELECT s FROM Song s WHERE s.playCount > 0 ORDER BY s.playCount DESC, s.createdAt DESC")
    Page<Song> findTrendingSongs(Pageable pageable);

    /**
     * Find songs similar to given song (by audio features)
     */
    @Query("SELECT s FROM Song s WHERE s.id != :songId " +
           "AND s.danceability BETWEEN :danceability - 0.1 AND :danceability + 0.1 " +
           "AND s.energy BETWEEN :energy - 0.1 AND :energy + 0.1 " +
           "AND s.valence BETWEEN :valence - 0.1 AND :valence + 0.1 " +
           "ORDER BY ABS(s.danceability - :danceability) + ABS(s.energy - :energy) + ABS(s.valence - :valence)")
    List<Song> findSimilarSongs(
        @Param("songId") Long songId,
        @Param("danceability") Double danceability,
        @Param("energy") Double energy,
        @Param("valence") Double valence
    );

    /**
     * Find songs by multiple genres
     */
    @Query("SELECT s FROM Song s WHERE LOWER(s.genre) IN :genres")
    List<Song> findByGenres(@Param("genres") List<String> genres);

    /**
     * Find songs by multiple artists
     */
    @Query("SELECT s FROM Song s WHERE LOWER(s.artist) IN :artists")
    List<Song> findByArtists(@Param("artists") List<String> artists);

    /**
     * Count songs by genre
     */
    @Query("SELECT s.genre, COUNT(s) FROM Song s WHERE s.genre IS NOT NULL GROUP BY s.genre ORDER BY COUNT(s) DESC")
    List<Object[]> countSongsByGenre();

    /**
     * Count songs by release year
     */
    @Query("SELECT s.releaseYear, COUNT(s) FROM Song s WHERE s.releaseYear IS NOT NULL GROUP BY s.releaseYear ORDER BY s.releaseYear DESC")
    List<Object[]> countSongsByReleaseYear();

    /**
     * Find songs with missing audio features
     */
    @Query("SELECT s FROM Song s WHERE s.danceability IS NULL OR s.energy IS NULL OR s.valence IS NULL")
    List<Song> findSongsWithMissingAudioFeatures();

    /**
     * Find songs by search term (title, artist, or album)
     */
    @Query("SELECT s FROM Song s WHERE LOWER(s.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(s.artist) LIKE LOWER(CONCAT('%', :searchTerm, '%')) " +
           "OR LOWER(s.album) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Song> findBySearchTerm(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Find featured songs (high popularity and recent)
     */
    @Query("SELECT s FROM Song s WHERE s.popularityScore >= 80 ORDER BY s.popularityScore DESC, s.createdAt DESC")
    List<Song> findFeaturedSongs();

    /**
     * Find songs by average rating
     */
    @Query("SELECT s FROM Song s JOIN s.ratings r GROUP BY s ORDER BY AVG(r.ratingValue) DESC")
    List<Song> findSongsByAverageRating();
}
