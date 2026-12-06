package oes.dao.impl;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import oes.dao.PhotoDAO;

/** Demo-mode picture store: kept in memory until Tomcat stops. */
public class InMemoryPhotoDAO implements PhotoDAO {

    private final Map<Integer, byte[]> photos = new ConcurrentHashMap<Integer, byte[]>();

    @Override
    public void save(int userId, byte[] png) {
        photos.put(userId, png);
    }

    @Override
    public Optional<byte[]> find(int userId) {
        return Optional.ofNullable(photos.get(userId));
    }
}
