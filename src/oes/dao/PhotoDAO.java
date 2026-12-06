package oes.dao;

import java.util.Optional;

/** Data-tier contract for profile pictures (PNG bytes, one per user). */
public interface PhotoDAO {

    /** Stores or replaces this user's picture. */
    void save(int userId, byte[] png);

    Optional<byte[]> find(int userId);
}
